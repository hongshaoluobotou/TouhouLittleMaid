# 可选模组兼容维护

[返回仓库指南](../../AGENTS.md)

## 修改前检查

- 先查 `common/.../compat/<mod>/` 的共享逻辑，再看两个加载器的入口、依赖和运行时判定。依赖声明见 [Fabric](../../gradle/fabric.gradle) 和 [NeoForge](../../gradle/neoforge.gradle)。
- 软依赖通常用 `compileOnly`。NeoForge 26.3 的 JEI、Cloth Config、Jade、Curios 使用 `implementation`，26.4 使用 `compileOnly`。Fabric 开发目录已放入 Jade 时，重复添加运行时依赖会导致二次加载。
- 缺少可选模组时，通过 `CompatRegistry`、平台判断或加载器入口隔离外部类。服务端可达的类连方法签名和 `instanceof` 都要避开客户端类型。参考 `CuriosCompat` 与 `CuriosCompatClient`。改完软依赖隔离后实跑 `./gradlew :neoforge-26.3:runServer`。
- Patchouli 两端用 `libs/patchouli-xplat-26.3-94+port.2.jar` 编译，保留 `PatchouliCompat` 的反射回退。开发包禁止打入产物或作为玩家模组安装。Fabric 移植版要求更高的 Fabric API，详见 [依赖来源与运行要求](../../libs/PATCHOULI.md)。

## Carry On

四个目标通过 `carry_on_version` 固定 Modrinth 版本 ID，依赖为 `compileOnly`。联调默认关闭，用 `CARRY_ON=1` 或 `-Pcarry_on_dev_runtime=true` 将对应版本加入开发运行环境，环境变量优先。开启后，移除对应联调目录 `mods/` 中手动安装的 Carry On jar，避免重复加载。

```bash
CARRY_ON=1 ./gradlew :fabric-26.4:runClient
CARRY_ON=1 ./gradlew :neoforge-26.4:runServer
CARRY_ON=1 TACZ=modrinth ./gradlew :fabric-26.3:runClient
```

Carry On 2.12.4 和 2.13.1 仍读取 `carryon:block_blacklist` 和 `carryon:entity_blacklist`。两端沿用共享数据生成的黑名单。

安装 Carry On 后，双手空闲时按搬运键（默认左 Shift）右击女仆即可公主抱。任一手持有普通物品时，Shift + 右键切换坐姿。特殊物品仍走原有交互。Carry On 在服务端先尝试搬运，若未接管，女仆照常处理潜行交互。

首次 Shift + 右键女仆时，仅操作玩家可见教程气泡。抱起时搬运者在 HUD 看到气泡，放下后气泡回到女仆头顶，剩余时间不重置。服务端先检查女仆的气泡开关，再向操作玩家的客户端确认本地全局开关。任一开关关闭、客户端未及时回复或回复时女仆已被智能平板收纳时，均不消耗提示。服务端用隐藏进度 `touhou_little_maid:internal/carry_on_tutorial` 按存档、玩家记录。执行 `/advancement revoke @s only touhou_little_maid:internal/carry_on_tutorial` 可重测，无需重启。

`ChatBubbleManager.sendTextChatBubble` 发送仅指定玩家可见的文本。公开气泡沿用实体同步，搬运期间由 `CarriedChatBubbles` 向搬运者本人和追踪搬运者的玩家同步剩余时间。搬运者重连同一运行中的服务器时，会收到尚未过期的公开气泡快照。客户端按连接缓存公开气泡和个人教程，跨维度时保留原到期时间。HUD 同时检查本地全局开关和 Carry On 保存的女仆气泡开关。每次抱起都会发送快照，空快照会清除上一次的公开气泡。旁观者在女仆头顶看到公开气泡，包括抱起后走近的玩家。内置气泡通过 `SharedBubbleRenderer` 复用世界与 HUD 的内容绘制。

该联动移植自 [Better Carryon Maid](https://github.com/zxy19/better_carryon_maid) 的公主抱行为，现代版本在客户端把搬运者传给女仆动画，并继续由 Carry On 管理拾取、存储和放下。模型动画可以读取 `carryon_type`（`entity`）和 `carryon_is_princess`。

Carry On 缓存的女仆不参与世界 tick。提取渲染状态时，`CarryOnMaidRenderMixin` 用搬运者的 tick 推进动画，并将搬运上下文保存到 `EntityMaidRenderState.carryOn`，供异步动画读取。

`GeckoMaidEntity` 跳过搬运模型的离屏补帧，改在手部或玩家图层提交时推进主控制器。离屏补帧发生在取得搬运者之前，提前更新会让控制器在同一帧跳过 `vehicle$minecraft:player`，表现为女仆仍有动作却直立在玩家身前。

这两个版本的 `CarriedObjectRender` 将被搬运实体通过 `EntityRenderer#submit` 提交到调用方的 `SubmitNodeCollector`。旧版 `RenderFixer` 根据 `MultiBufferSource.BufferSource#fixedBuffers` 数量跳过附魔手持物和背部物品，依赖的缓冲区路径已经不存在。实机可用带附魔光效的手持物和背部物品检查第一人称及第三人称搬运渲染。

## TaCZ 联调

### 启动联调

四个目标均通过反射访问 TaCZ，编译时无需 TaCZ jar。[联调脚本](../../gradle/tacz.gradle)默认关闭，开启后将 TaCZ 及其前置加入运行类路径。用环境变量 `TACZ` 或 Gradle 属性 `-Ptacz_dev_runtime=` 指定分支，环境变量优先。`true` 在 Fabric 选择 `refabricated`，在 NeoForge 26.3 选择 `updated`。

| 分支 | 契约测试覆盖的移植版 | 加载器与游戏版本 | 运行前置 |
|---|---|---|---|
| `refabricated` | [q14433686-arch R1](https://github.com/q14433686-arch/TaCZ_Refabricated_Unofficial/releases) | Fabric 26.3、26.4、26.4.1 | Forge Config API Port |
| `modrinth` | [Unofficial Port 0.8.6](https://modrinth.com/mod/tacz-refabricated-unofficial-port) | Fabric 26.3 | Forge Config API Port、Player Animation Library |
| `updated` | [TACZ-updated 1.1.8](https://github.com/fmpapierz/TACZ-updated/commit/3c153b4a0d0fcd2ddb51762461acb28aa25f2755) | Fabric、NeoForge 26.3 | 无额外前置 |

```bash
TACZ=refabricated ./gradlew :fabric-26.3:runClient
TACZ=modrinth ./gradlew :fabric-26.3:runClient
TACZ=updated ./gradlew :neoforge-26.3:runClient
TACZ=refabricated ./gradlew :fabric-26.4:runClient
```

- 准备启动时只解析所选目标的 TaCZ 联调包。使用本地 `updated` 包时，也只检查所选目标配置的文件。
- `:fabric-26.4` 默认使用[本目标的版本配置](../../fabric-26.4/gradle.properties)启动 Minecraft 26.4.1，TaCZ 随实际游戏版本选择 R1 发布包。TLM 的产物标签为 `26.4-26.4.1`。NeoForge 26.4 系列暂无对应的 TaCZ 移植包。
- `updated` 默认在目标模块的 `build/tacz/` 下用上游 Wrapper 构建固定提交。已有同版本产物时可指定 `-Ptacz_fabric_updated_jar=/path/to/fabric.jar` 或 `-Ptacz_neoforge_updated_jar=/path/to/neoforge.jar`。

### 实机验收清单

上表记录 CI 覆盖的发行包。下面的操作需要启动对应游戏版本手动验证，契约测试通过不代表这些行为已经实测。

给女仆主手装备 TaCZ 枪械，将匹配的弹药放入背包，选择「枪械」任务。未安装 TaCZ 时不注册该任务。

- 将狙击枪、步枪、手枪的索敌距离依次设为 32、48、16 格。步枪应能锁定 40 格外的可见目标，切换到手枪后应脱战。
- 测试狙击枪首发时，先完成拔枪并确保膛内有弹，再放出目标。`getSynAimingProgress()` 达到 `1.0` 后才能开火。
- 保持目标可见，在旧枪换弹期间切换到已装填的新枪。新枪应在完成拔枪和瞄准后开火，旧枪的冷却应已清除。攻速倍率只影响成功开火后的间隔。
- 将攻速倍率设为 `0.005`，用半自动枪持续攻击同一可见目标。首发后至少等待 2000 刻才能再次开火，不能在第 1200 刻附近提前开火。
- 普通枪弹匣为空时，先由 TaCZ 检查可用弹源。背包已有匹配的弹药箱或使用虚拟备弹时，不应触发 `MaidRequestItemEvent`。背包直读型枪械缺弹时可请求实体子弹，无需换弹动作。
- 默认背包第一排第六格是装饰栏。分别放入和取出枪、镐，确认背部展示实时更新。关闭「显示背部物品」后两者都应隐藏，重新打开后应恢复。
- 在 Fabric 多人游戏中，仅将某种普通物品加入客户端的 `MaidBackpackBlackList`，确认仍能拖拽分配到多个背包槽。改为仅在服务端禁用该物品，确认普通放入、拖拽和 Shift 转移均被拒绝，包括向已有物品堆叠。原有物品仍可取出。

### 实现

- 共享逻辑在 `compat/gun/tacz/`，由 `TaczCompat.init()` 注册任务和事件。`TaczApi` 声明运行时与契约测试共用的反射签名。`TaczGunAccess` 缓存解析出的成员，枪包索引每次重新查询。
- `OptionalMixinPlugin` 在目标类存在时启用 `TaczAmmoInventoryMixin`。`TaczAmmoInventory` 在 TaCZ 首次查询弹药时才接入女仆背包。
- `client/TaczGunPose` 提取动作快照，供 Gecko 动画和 Molang 的 `tac_*` 变量使用。模型可用 `tac:aim:fire$tacz:minigun` 这类动作名覆盖单把枪的动画。
- 缺少射击或瞄准等必要接口时跳过任务注册。可选动画标记和外部弹药请求独立降级。开镜完成后才尝试射击，拉栓和换弹按 TaCZ 的返回结果重试。无法读取拔枪状态时，在进入战斗时补一次拔枪。

#### 射击与补弹流程

`GunShootTargetTask` 负责女仆的行为间隔。`TaczGunAccess` 调用 TaCZ 的拔枪、瞄准和换弹动作，动作持续时间由 TaCZ 自己维护。

```mermaid
flowchart TD
    A["发现可见目标并准备拔枪"] --> B{"本轮是否可以尝试射击"}
    B -->|冷却中或攻速为零| C["等待后续游戏刻"]
    B -->|可以尝试| D{"瞄准状态和进度是否到位"}
    D -->|没有| E["切换瞄准状态或等待进度"]
    D -->|到位| F["调用 TaCZ 射击接口"]
    F -->|成功| G["按射击模式和攻速计算间隔"]
    F -->|未拔枪或需要拉栓| H["执行相应动作后短暂等待"]
    F -->|缺弹| I["按直读或弹匣类型处理补弹"]
    F -->|动作未结束或其他结果| J["按结果安排重试"]
    C --> B
    E --> B
    G --> B
    H --> B
    I --> B
    J --> B
```

背包直读型枪械通过物品请求补齐实体弹药。普通枪械先由 TaCZ 检查弹药箱、虚拟备弹和其他弹源，确认缺少可用实体弹药时才向外部存储请求。失去目标时，射击行为会清除自己的冷却并收镜。

### 契约测试

发布 CI 的 `TaCZ API Contract` 作业用 `collectTaczContractJar` 收集六份移植包。测试核对生产代码使用的反射签名和射击结果枚举，并从编译后的 Mixin 读取目标类和注入描述符。26.4.1 沿用 26.4 的契约，仅额外核对取弹 Mixin 目标方法。

Fabric 26.4 的收集任务会取两个版本的 R1。普通的 `runClient` 和 `runServer` 只解析本目标 `minecraft_version` 对应的包。

契约通过后才进入构建和发布。两个作业使用独立的 Gradle 缓存键，普通 CI 构建不会恢复含 TaCZ 包的契约缓存。常规 `build` 不下载 TaCZ。

已有发行包时，可以直接运行以下命令。相对路径从仓库根目录解析，Windows 用 `;` 分隔多个文件。测试只读取字节码和模组元数据，未指定文件时跳过。

```bash
./gradlew :fabric-26.3:test --tests '*TaczApiContractTest' -Ptacz_contract_jars=/path/to/fabric.jar:/path/to/neoforge.jar
```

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
