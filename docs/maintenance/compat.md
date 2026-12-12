# 可选模组兼容维护

[返回仓库指南](../../AGENTS.md)

## 修改前检查

- 先查 `common/.../compat/<mod>/` 的共享逻辑，再看两个加载器的入口、依赖和运行时判定。依赖声明见 [Fabric](../../gradle/fabric.gradle) 和 [NeoForge](../../gradle/neoforge.gradle)。
- 软依赖通常用 `compileOnly`。NeoForge 26.3 的 JEI、Cloth Config、Jade、Curios 使用 `implementation`，26.4 使用 `compileOnly`。Fabric 开发目录已放入 Jade 时，重复添加运行时依赖会导致二次加载。
- 缺少可选模组时，通过 `CompatRegistry`、平台判断或加载器入口隔离外部类。服务端可达的类连方法签名和 `instanceof` 都要避开客户端类型。参考 `CuriosCompat` 与 `CuriosCompatClient`。改完软依赖隔离后实跑 `./gradlew :neoforge-26.3:runServer`。
- Patchouli 两端用 `libs/patchouli-xplat-26.3-94+port.2.jar` 编译，保留 `PatchouliCompat` 的反射回退。开发包禁止打入产物或作为玩家模组安装。Fabric 移植版要求更高的 Fabric API，详见 [依赖来源与运行要求](../../libs/PATCHOULI.md)。

## 26.3 实现索引

Jade 的物品栏提供器要在各自的 `JadePlugin` 中成对调用 `registerItemStorage` 和 `registerItemStorageClient`。
缺少客户端注册时，整行物品会消失。Fabric 的 `MaidItemStorageProvider` 使用三参数 `containerGroup` 显式传入容器查找函数。
两参数重载只把传入的容器用作缓存键，自动查找无法从 `EntityMaid` 获取 `Container`。

| mod | 落地位置 | 关键结论 |
|---|---|---|
| IronChest | 无代码 | 26.3 已走通用容器能力（`BaseContainerBlockEntity.canOpen` + `Capabilities.Item.BLOCK`/`instanceof Container`），**不恢复** 1.21 的 `IronChestType`（会引入死代码） |
| Iris（替代 Oculus） | `MaidFishingHookRenderer` 判 `IrisCompat.isInstalled()`；`FabricIrisCompat`（与 `NeoForgeIrisCompat` 对称） | 删除 `OculusCompat`；modid 探测 `oculus` → `iris` |
| TheOneProbe | `common/compat/top/TopProviders`、`neoforge-26.3/compat/top/NeoForgeTopPlugin`（IMC `getTheOneProbe`）、`fabric-26.3/compat/top/FabricTopPlugin`（`theoneprobe` entrypoint） | 不恢复无消费者的 `AddTopInfoEvent` |
| Simple Hats | `common/compat/simplehats/SimpleHatsCompat` | Bedrock 与 Gecko 变换不同，拆 `submitBedrock`/`submitGecko`；`extract` 必须传 `LivingEntity`（`updateForLiving` 会解引用 `entity.level()`）；`HatItemCheck` 隔离类加载，含 `HatItemDyeable` |
| Travelers Backpack | `neoforge-26.3/compat/tbackpack/*` | 容器访问走 NeoForge 通用 `Capabilities.Item.ITEM`（`ItemAccess.forStack(stack)` 作 context，得 `ResourceHandler<ItemResource>`），**不要**引用 `getStorageForInputOutput()` 的返回类型：11.4.5 是 `inventory.handler.StorageAccessWrapper`（ItemHandler 风格）、11.4.6 改成 `inventory.StorageAccessWrapper`（`ResourceHandler` 风格），绑死任一侧都会让另一侧运行期 `NoClassDefFoundError`；能力缺失时按空容器降级。写入经能力落到物品的 `BACKPACK_CONTAINER` 组件，是持久化的；物品包名 `...items` → `...item` |
| PatPat | `common/compat/patpat/{PatPatCompat,PatPatRenderer}` | 26.3 无实体引用的 render state，改存 `EntityMaidRenderState.maidEntityId` 并用 `level.getEntity(id)` 反查；原版 `LivingEntityRenderer` 路径由 PatPat 自身 mixin 处理，TLM 只在 **GECKO** 自绘分支显式调用；**YSM 分支未注入**（26.3 YSM 渲染由外部 ModernYSM 接管，需在那边挂） |
| REI | `common/compat/rei/*`、`neoforge-26.3/compat/rei/MaidREIClientPlugin`（`@REIPluginClient`）、`fabric-26.3/compat/rei/MaidREIClientPlugin` + `rei_client` entrypoint | 只做祭坛分类/展示、工作站、排除区、折叠条目（手办/坐垫）、手办信息页；**26.3 已无合成台/熔炉背包容器 → 不再注册 transfer handler 与对应 click area**；`Display#getSerializer()` 返回 null（纯客户端展示） |
| EMI | `common/compat/emi/*`（`@EmiEntrypoint` + Fabric `emi` entrypoint 共用同一类） | 同上不含 recipe handler；`EmiRegistry` 无 `getRecipeManager()`，配方改从 `ClientAltarRecipes.get()` 取；API jar 需本地 vendoring 到 `libs/`（`link-fgfgui/emi` release 62）；手办信息页（`EmiInfoRecipe`）在启动期因 EMI 在自己 worker 线程上 `Font.split` 烘焙 CJK 字形而失败，已降级为 try/catch 跳过（见 [渲染与模型](minecraft-26.3.md#渲染与模型)） |
| Kaleidoscope Cookery | 仅 Fabric：`fabric-26.3/compat/kaleidoscope/*` | 26.3 只有第三方 Fabric 移植（modid 仍 `kaleidoscope_cookery`）；NeoForge 端无上游 → `neoforge-26.3/compat/kaleidoscope/KaleidoscopeCompat` 保留空壳（现有接线仍引用） |

### 配方、物品与事件 API

- `JERIUtil.recipeMaker` 已补齐：26.3 的 `AltarRecipe` 固定带 `result`（`ItemStackTemplate`）与 `entity`，
  不再需要 1.21 的 `ENTITY_PLACEHOLDER` 占位替换。
- `Ingredient#getItems()` 已移除，改用 `ingredient.items()`（`Stream<Holder<Item>>`）。
- `Item#getDescription()` 已移除，用 `item.getName(item.getDefaultInstance())`。
- `NonNullList.copyOf` 在 Fabric 侧不可用（NeoForge 补丁），统一改 `NonNullList.create()` + `addAll`。
- `SoundEvents.GENERIC_EAT` 现在是 `Holder.Reference`，需 `.value()`。
- `Widgets.withTranslate` 26.3 只有 2 参（`Widget, double, double`）。
- REI 的 `EntryStacks` 重载引用 architectury `FluidStack`，方法解析要求该类在类路径上 → 两端都加
  `compileOnly architectury-api`；Fabric 端 `me.shedaniel.math` 在 cloth-config 的 jar-in-jar（`basic-math`）里，
  需额外 `compileOnly "me.shedaniel.cloth:basic-math:0.6.1"`。
- curios 17 起 `CurioChangeEvent` 是**抽象类**，NeoForge 事件总线只接受具体子类（给抽象类 `register` 会抛
  `IllegalArgumentException: Cannot register listeners for abstract class …`）。装备/卸下物品派发的是
  `CurioChangeEvent.Item`（带 `getFrom()`/`getTo()`/`getSlotContext()`），槽位状态变化是 `CurioChangeEvent.State`。
- Simple Hats、PatPat、REI、EMI、TOP 的客户端渲染需要在支持 OpenGL 的环境实机验证。

## 26.3 上游调研快照（2026-11-16）

以下信息用于追溯迁移选型。实际依赖以构建脚本和 `libs/` 为准。恢复兼容前先核对目标版本是否有可用上游。

调查基线为 `origin/1.21`（1.21.1，NeoForge 单端）至 `multiloader`（26.3 双端）。当时通过 Modrinth API 和 GitHub 检索，第三方移植只收录至少 5 个 star 且有 26.3 迹象的仓库。

### 当时可用的版本

| mod | 26.3 坐标 / 来源 | 前置 | 双端 |
|---|---|---|---|
| REI | `maven.modrinth:rei:26.3.824+neoforge` | cloth-config、architectury-api | ✅ fabric `26.3.824+fabric` |
| TheOneProbe | `maven.modrinth:the-one-probe:26.3_neo-16.0.2` | 无 | ✅ `26.3-16.0.2-fabric` |
| CarryOn | `maven.modrinth:carry-on:2.12.2` | 可选 cloth-config | ✅ |
| PatPat | `maven.modrinth:patpat:1.3.2+26.3+neoforge` | yacl、cloth-config | ✅ |
| Travelers Backpack | `maven.modrinth:travelersbackpack:26.3-11.4.6` | curios/accessories | ✅ |
| Simple Hats | `maven.modrinth:simple-hats:26.3-Neo-0.4.1` | 可选 curios/trinkets | ✅ `26.3-Fabric-0.4.1` |
| Iris（替代 Oculus） | `maven.modrinth:iris:1.11.7+26.3-neoforge` | sodium | ✅ |
| IPN | `maven.modrinth:inventory-profiles-next:neoforge-26.3-2.3.8` | libipn | ✅ |
| IronChest（第三方） | `4nner/IronChests` v3.0.0（GitHub Release / Modrinth），**拆成 Iron Chest + Iron Core 两个 jar** | 无 | ✅ 双端 |
| EMI（第三方 fork） | `link-fgfgui/emi` 分支 `26.3`，GitHub Releases（`emi-…+26.3+neoforge.jar` + `neoforge-api.jar`） | 无 | ✅ Fabric+NeoForge（目标 NF `26.3.0.83`） |
| Kaleidoscope Cookery（第三方） | `NightEpiphany/KaleidoscopeCookery-Refabricated`，Modrinth `1.6.0.9-fabric+mc26.3` | 无 | ⚠️ **仅 Fabric** |

### 有版本但需重写

- **Sodium** `mc26.3-0.9.3-beta.5-neoforge`：26.3 Renderpearl 拆分后 `VertexBufferWriter`/`EntityVertex`
  直写顶点桥接基本失效，桥接层需按新 API 重写，或 26.3 先关闭该桥接。

### 当时未找到可用的 26.3 版本

| mod | 上游最新 | 备注 |
|---|---|---|
| KubeJS / Rhino | 26.1.2 | 官方 `2603` 分支内容仍是 26.1.2（空壳 WIP）；fork 最高 3★ |
| EMI 官方 | 1.21.1 | 只有第三方 fork（见上表） |
| Embeddium | 1.21.4 | NeoForge 端 Sodium 原生已可用 → 26.3 无存在意义，放弃 |
| TaCZ | 1.21.1 | 官方/MUKSC port（已 archived）/Refabricated 全停 1.21.1；fork 最高 2★ |
| Superb Warfare | 1.21 | 本体停 1.21；**前置 KotlinForForge 6.5.0 已支持 26.3**，卡点纯在本体 |
| Oculus | 1.20.1 | 最高 fork `NeOculus` 6★ 停 1.21.1 → 改用 Iris，modid 探测从 `oculus` 改 `iris` |
| JMC（Just More Cakes!） | 1.21 | 注意不是 JourneyMap；官方 5★ 停更，fork 全 0★ |
| Ponder / Create | Ponder `mc26.1/dev`；Create 1.21.1 | 第三方 Create-Fly（Fabric 26.3）把包名重写成 `com.zurrtum.create.ponder`，基于 `net.createmod.ponder` 的兼容无法直接编译 |
