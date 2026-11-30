# AGENTS.md

## Agent behavior

- Default to Simplified Chinese for user-facing replies; keep code, commands, identifiers, logs, and API names verbatim.
- 迁移原则：只还原上游功能，不引入新功能；排障用的临时探针/命令（如曾经的 `/tlm jade_probe`）收尾时必须移除。
- 子代理禁止任何 git 写操作（`stash`/`commit`/`checkout`/`reset` 等），只用只读命令；并发子代理不超过 7 个。
- MC 源码在 `/tmp/opencode/mc_merged/`（Mojang 名反编译）与 `/tmp/opencode/mc-src/`；禁止 `find /`。
- vendored 禁区：`geckolib3/`、`molang/`、`api/game/`、`api/client/decoder/` 一律不优化、不重构。

## Project shape

- Multi-loader Gradle build for `touhou_little_maid`: `common/` (shared sources/resources, not a Gradle project),
  `neoforge/`, `fabric/`, plus `modules/maid-manager-codegen`.
- Current project coordinates come from `gradle.properties`: Minecraft `26.3`, NeoForge `26.3.0.101`,
  Fabric Loader `0.19.5`, Fabric API `0.161.0+26.3`, group `com.github.tartaricacid`.
- Gradle wrapper is `9.8.2` (Fabric Loom 1.19.3 requires Gradle >= 9.8.0); all modules use Java 25, while
  `:maid-manager-codegen` uses Java 21.
- `common/src/main/java` and `common/src/main/resources` are added to both loader modules via `srcDir`;
  `common/src/generated/resources`（仅 `data/`）is the shared datagen output. Shared code must stay loader-agnostic.
- NeoForge module uses ModDevGradle `2.0.148`; Fabric module uses Fabric Loom `1.19.3`. Minecraft 26.3 is
  unobfuscated, so the Fabric module does not declare `mappings` (see the 26.3 `fabric-example-mod`).
- NeoForge entrypoints are `neoforge/.../neoforge/TouhouLittleMaidNeoForge.java` (`@Mod`) and `TouhouLittleMaidClient.java`
  (`@Mod(..., dist = Dist.CLIENT)`); the Fabric entrypoint is `fabric/.../fabric/TouhouLittleMaidFabric.java`
  (`ModInitializer`, plus a `client` entrypoint and a `jade` entrypoint in `fabric.mod.json`).
- Platform abstraction lives in `common/.../platform/`: `IPlatformHelper` + `Platform`, implemented by
  `platform/neoforge/NeoForgePlatformHelper` and `platform/fabric/FabricPlatformHelper` and registered through
  `META-INF/services` in each loader module.
- Registry wiring is per loader: shared definitions live in `common/.../init/` (`CommonInit.bootstrap()` /
  `commonSetup()`, `Init*`); NeoForge 侧由 `TouhouLittleMaidNeoForge.initRegister(...)` 接线 `neoforge/init/Init*`，
  Fabric 侧由 `TouhouLittleMaidFabric` 调 `Fabric*Registrations`（实体/附加数据/兼容等）。客户端注册同理分端
  （NeoForge `client/`、Fabric `fabric/client/`）。
- `common/.../network/NetworkHandler` only sends (`sendToServer`/`sendToClientPlayer`/`sendToNearby`, via
  `Platform#get().getNetworkHelper()`). Payload registration is per loader: `NeoForgeNetworkRegistration`
  (`RegisterPayloadHandlersEvent`, each packet's `TYPE`/`STREAM_CODEC`/`handle`) and `FabricNetworkRegistration`
  (`PayloadTypeRegistry` + `ServerPlayNetworking`/`ClientPlayNetworking`); client handlers live in
  `client/NeoForgeClientPacketHandlers` and `fabric/FabricClientPacketHandlers`.
- `neoforge/src/main/resources/META-INF/neoforge.mods.toml` wires the mixin config and access transformer; keep it in
  sync with `touhou_little_maid.mixins.json` and `META-INF/accesstransformer.cfg`. Fabric uses
  `touhou_little_maid.fabric.mixins.json`; a mixin must be registered on **both** sides to take effect in both loaders.
- 迁移状态：已完成（26.3 双端可构建、可运行）。共享逻辑在 `common/`，`neoforge/` 只剩平台专有（`@Mod` 入口、
  `neoforge/init`、`neoforge/compat`、事件桥、datagen 接线、mixin 专有项），`fabric/` 只剩入口 + `platform/fabric` +
  `compat` + 各注册桥。发布产物双端都由 `shadowJar` 产出（`mcLib` shade + relocate），CI 见
  `.github/workflows/gradle-publish.yml`（触发路径 `common/**`、`neoforge/**`、`fabric/**`、`modules/**`）。

## Source map

- `common/src/main/java/com/github/tartaricacid/touhoulittlemaid` holds loader-agnostic code; move packages here as
  they are ported, and keep them free of `net.neoforged`/`net.fabricmc` imports.
- `common/src/main/resources` is handwritten shared assets/data; `common/src/generated/resources` is datagen output.
- `common/.../compat/` holds shared soft-integration glue (e.g. `compat/jade/provider/` providers used by both loaders).
- `neoforge/src/main/java/...` holds NeoForge-specific code: `neoforge/`（`@Mod` 入口 `TouhouLittleMaidNeoForge`
  + `NeoForgeNetworkRegistration`）、`neoforge/init/`（`Init*` 注册）、`neoforge/compat/`（`NeoForge*Compat`
  软依赖适配）、`init/`（`InitBrainsNeoForge`/registry）、`client/`、`event/`（含 `MaidEventBridge`/
  `MaidEventBusRegistry`）、`api/event/`、`datagen/`、`mixin/`、`platform/neoforge/`、`compat/<mod>/`。
- `fabric/src/main/java/...` holds the Fabric entrypoints (`TouhouLittleMaidFabric`, `TouhouLittleMaidFabricClient`),
  `Fabric*Registrations` bridges, `client/` (`FabricClientHooks`/`FabricClientEvents`/`FabricClientPacketHandlers` …),
  `compat/` (incl. `compat/jade/JadePlugin`), `mixin/`, and `platform/fabric/`; `fabric/src/main/resources` holds
  `fabric.mod.json` and the Fabric mixin config.
- `datagen/` contains data providers used by `runData`; `datapack/` contains runtime datapack reload/data logic.
- `mixin/` contains common mixins, `mixin/client/` client mixins, and `mixin/accessor/` accessors.

## Commands

- Use the wrapper from the repo root. On Windows: `.\gradlew.bat <task>`; on Unix-like shells: `./gradlew <task>`.
- Full verification/build (both loaders): `.\gradlew.bat build` or `.\gradlew.bat check`.
- NeoForge module: `.\gradlew.bat :neoforge:build`, and `:neoforge:runClient`, `:neoforge:runServer`,
  `:neoforge:runGameTestServer`, `:neoforge:runData`.
- Fabric module: `.\gradlew.bat :fabric:build`, `:fabric:runClient`, `:fabric:runServer`.
- Tests: `.\gradlew.bat test`; no committed Java tests were found, and `src/test` is ignored.
- Distributables: `:neoforge:assemble`（依赖 `shadowJar`，普通 `jar` 任务被禁用）与 `:fabric:build`（Loom `jar`
  内联 `shadowJar` 的已 relocate 产物，中间包落在 `fabric/build/shadow`）。
- Focused codegen module check: `.\gradlew.bat :maid-manager-codegen:build`.
- Local publish target is Maven local only: `.\gradlew.bat :neoforge:publishToMavenLocal`.

## Build and generated-source gotchas

- `settings.gradle` enables Foojay toolchain resolution, so prefer Gradle toolchains over hardcoding `JAVA_HOME`.
- `runData` (NeoForge) writes generated resources to `common/src/generated/resources/`, which is included in both
  modules' resource source sets; avoid hand-editing datagen output unless that is explicitly intended.
- Annotation processing writes Java sources under `<module>/build/generated/sources/annotationProcessor/java/main`,
  which is included in that module's `sourceSets.main`. `common/src/main/java` is compiled by both modules, so both
  run the `maid-manager-codegen` processor.
- `MaidManagerDefGenerator` generates `MaidManagers`, `MaidManagerBootstrap`, and `MaidManagerHost` from
  `@MaidManagerDef`; if those classes appear missing, run `compileJava`/`build` instead of creating them manually.
- 26.3 的 `GlobalLootModifierProvider` 只写 `data/<ns>/loot_modifiers/<name>.json`（每条自带 `type`），不再生成聚合的
  `data/neoforge/loot_modifiers/global_loot_modifiers.json`；残留该文件会被 `LootModifierManager` 当作 GLM 条目解析并报
  `No key type in MapLike[...]`，从旧版本搬 datagen 输出时要删掉。
- `:neoforge:compileJava` is intentionally forced out-of-date to regenerate refmap output, so do not assume it will be
  a cheap up-to-date check.
- Soft integrations are mostly `compileOnly` dependencies plus runtime `ModList`/`CompatRegistry` checks. Libraries
  declared in the `mcLib` configuration are shaded + relocated to
  `com.github.tartaricacid.touhoulittlemaid.libs.*` by **both** loaders (`:neoforge:shadowJar`, and Fabric's
  `shadowJar` inlined into Loom's `jar`); dev runs use the original classpath. Do not add broad dependencies to the
  published jar accidentally.
- 双端 `shadowJar` 都带构建期校验（类完整性 + `META-INF/services` 声明可解析），`sourcesJar` 会剔除 mod 元数据与
  service 声明，避免被 FML 当 mod 扫描。
- No Spotless/Checkstyle/PMD/Prettier-style lint or formatter config was found; rely on existing Java style and Gradle
  `check`.

## 双端约定与已知坑（迁移沉淀）

> 迁移已完成，以下为双端维护中反复踩到的坑；新增/改动代码前先对照，别重犯。

### 注册与装配

- 注册表"注册成功"≠"生态位生效"：原版有派生数据结构的注册类型，必须两端都触发派生逻辑。典型是 `PoiType`——
  Fabric 端必须经 `PoiHelper.register`（见 `FabricRegistryHelper`）填充 `PoiTypes.TYPE_BY_STATE`，否则模组方块的
  POI 记录恒空，女仆在 Fabric 端找不到棋盘/床/餐桌。
- 注册名必须是**两端可复现的常量**：Fabric 登录期会做注册表同步（`ClientRegistrySyncHandler`），两端 id 不一致
  直接 `Registry remapping failed` 拒绝连接。曾用 `"chat_bubble_" + Integer.toHexString(System.identityHashCode(serializer))`
  生成 `fabric-object-builder-api-v1:tracked_data_handler` 的条目，两端 hash 天然不同 → 客户端进不了服。实体数据
  序列化器现由 `IEntityHelper#registerDataSerializer(Identifier, EntityDataSerializer)` 显式传 id（`maid_chat_bubble`，
  与 `InitEntitiesNeoForge` 对齐），注册名里禁止出现 identityHashCode / 随机数 / 时间戳。
- 双端入口/客户端初始化必须逐项对账：`InfoGetManager.onClientSetup()`、`HardcodedAnimation.register()` 都曾只在
  单端接线（表现为"列表恒空/某端无数据"）。服务端登录期同理：NeoForge `EnterServerEvent`
  （`PlayerLoggedInEvent`）里的首次进服奖励触发器必须同步到 Fabric 的 `FabricServerEvents`
  （`ServerPlayConnectionEvents.JOIN`），漏了就是"全新玩家进服拿不到魂符"。
- 数据包重载监听要双端各注册一份（`KaomojiDataReloadListener`/`SkillsDataReloadListener` 曾漏 Fabric，
  见 `FabricDataPackReloadListeners`）。
- 新增 item tag 必须同时补 `tag.item.<namespace>.<path>`（路径里的 `/` 换成 `.`）到 `zh_cn.json`/`en_us.json`：
  Fabric 的 `fabric-convention-tags-v2` 会在 dev 环境打「Untranslated Item Tags」WARN，EMI 的 `EmiTagKey`
  也用同一套键，缺翻译会刷一屏 `[EMI] Untranslated tag #…` ERROR 并在物品里显示裸 id。
- 软依赖兼容类必须按端拆分，**不能**把客户端代码留在服务端也会加载的类里：专用服务器会加载
  `compat/*` 的公共类（`CompatRegistry` 的 `InterModEnqueueEvent` 会调 `CuriosCompat::init`），类校验阶段
  会解析 `instanceof`/返回值里出现的 client 类型 → `NoClassDefFoundError: net/minecraft/client/...`，
  整个 mod 加载失败。范本：`compat/curios/CuriosCompat`（服务端：`init`/`create`/`isLoaded*`）+
  `compat/curios/client/CuriosCompatClient`（客户端：按钮、`RegisterMenuScreensEvent`、翻页）。
  改完必须实跑 `:neoforge:runServer` 验证（客户端跑通不代表服务端能起）。
- Jade 软集成（`compileOnly` + 运行时 `ModList` 判定，缺失时零类加载触达）：实体物品栏必须
  `registerItemStorage` + `registerItemStorageClient` **双端成对**注册，漏客户端整行静默消失；`containerGroup`
  必须用 3 参重载自供 finder（2 参重载的容器参数只是缓存 key，产数走自动检出，`EntityMaid` 不是 `Container` 恒
  null）。范本：`fabric/compat/jade/provider/MaidItemStorageProvider`、`common/compat/jade/provider/*`。
- Fabric 附加数据键是 `fabric:attachments`，经 `IAttachmentHelper.attachmentsNbtKey()` 平台委派，勿硬编码命名空间。

### 26.3 API 语义

- API 移除后的"编译通过式替换"必须核对语义等价（`stack.canEquip` → `LivingEntity#isEquippableInSlot`，基于
  `EQUIPPABLE` 组件槽位匹配）。
- 实体自驱移动（`Entity#move(MoverType.SELF)`）必须覆写 `getMoveSimulationType()`（双端模拟用
  `SERVER_AND_CLIENT`，对照原版 `ItemEntity`/`ExperienceOrb`），否则 dev 环境 `IS_RUNNING_IN_IDE` 断言崩溃。
- 纹理/GL 注册必须在渲染线程（`Minecraft#execute` 投主线程）；异步线程里注册会无声挂死，且零日志。
- submit-node 渲染重写后，"条件分支里的 `submitModel`"外移必须确认无条件主路径仍在（曾整段丢失 → 方块透明，
  只剩挖掘裂纹层）。
- 模型烘焙对每个模型强制解析 `particle` 槽；26.3 已无 `builtin/entity`，`minecraft:special` 物品的 base 模型须是
  普通模型 + 显式 `textures.particle`，贴图落在 `textures/item`（items 图集）或 `textures/block` + blocks 图集
  single 源内（对照原版 `item/template_chest|skull`）。
- 女仆承伤复用原版 `LivingEntity#actuallyHurt`（`EntityMaid` 只调 `super`），模组减伤
  （`MaidHurtEvent` → 饰品 `onInjured` → `MaidDamageEvent`）抽在加载器无关的
  `MaidDamagePipeline#applyModDamageReductions`，注入点都是"护甲/魔抗之后、吸收之心之前"：
  NeoForge 用 `LivingDamageEvent.Pre` 监听器（`EventPriority.HIGH`，早于 curios 默认优先级），
  Fabric 用 `LivingEntityDamageMixin` 在 `getDamageAfterMagicAbsorb` 的 `RETURN` 注入
  （Fabric 无扣血前改伤害事件）。护甲/魔抗/吸收/扣血都交还原版，别再手写复刻 `actuallyHurt`。
- 实体构造期约束：`defineSynchedData` 由 `Entity` 构造器调用，此时子类字段（`LivingEntity.equipment` 等）尚未
  初始化——只能写常量，禁止调用 `isInvulnerable()` 这类可被第三方 mixin 改写的状态方法（libjf-data-v0 注入
  `isInvulnerable → getItemBySlot` 后直接 NPE）。
- 非渲染线程禁止触达字体：`Font#split/width` 会按需烘焙字形（`UnihexProvider$Glyph.bake` →
  `FrontendCommandEncoder.writeToTexture`），26.3 要求此时没有打开的 render pass。EMI 的 `EmiInfoRecipe`
  构造器会立即 `Font.split`，而 EMI 在**自己的 worker 线程**上跑插件注册 → 启动期撞上加载界面的 pass 就抛
  `IllegalStateException: Close the existing render pass before performing additional commands`，整条插件注册
  中断（曾连带 `hideStacks` 被跳过）。`MaidEmiPlugin#registerInfoRecipe` 因此单独 try/catch 且排在最后。

### dev 与生产的差异

- Fabric 的 access widener 必须在 `fabric.mod.json` 里声明 `"accessWidener": "touhou_little_maid.accesswidener"`：
  Loom 只在 dev/编译期应用 AW，漏声明时生产环境对 `extendable` 成员的覆写会在类加载阶段抛
  `IncompatibleClassChangeError`（`EntityMaid` 覆写 `Entity#getEyeHeight(Pose)` 即此），对 `accessible` 成员的
  访问抛 `IllegalAccessError`。NeoForge 侧对应 AT 由 `neoforge.mods.toml` 的 `[[accessTransformers]]` 接线。
- dev 跑通 ≠ 生产跑通：改元数据/资源后 `:fabric:build` 完要检查 jar 内 `fabric.mod.json`、`.accesswidener`、
  mixin 配置是否齐全。
- 读模组内资源目录禁止用 `IModFile#getFilePath()` 拼路径：dev 它是 `build/classes/java/main`（资源在
  `build/resources/main`），prod 它是 jar **文件**路径，两种情况下 `resolve(prefix)` 都不是目录（曾让
  `CommonDefaultPack` 双端都解包失败，全新安装会一个默认女仆模型都没有）。统一走
  `modFile.getContents().visitContent(prefix, visitor)`——FML 用 `CompositeJarContents` 统一处理「目录 / jar /
  多内容根」，`visit(name, resource)` 的 `name` 是相对内容根的**全路径**，需 `substring(prefix.length())`；
  实现见 `platform/neoforge/NeoForgeModResources#copyFolder`（Fabric 侧对应 `ModContainer#getRootPaths()` 遍历）。
- `gradlew :neoforge:runServer` 满屏 `> > > >` / 敲指令没反应：两个现象同一个根因——**Gradle 的 `JavaExec` 默认不给子进程
  接 stdin**（`ProcessStreamsSpec.standardInput` 初值为 null，子进程拿到空流），Fabric 的 Loom 在 `AbstractRunTask` 里显式
  `setStandardInput(System.in)`，MDG 没有。于是 NeoForge 专用服务器里：JLine 打开时 `TerminalHandler` 的
  `while (running) reader.readLine(">")` 每轮立刻拿到空串 → `>` 提示符无限重印（忙等，DEBUG 下 5MB/100s）；JLine 关掉后
  回落到原版 `BufferedReader` 控制台，`readLine()` 立刻返回 null → 控制台线程直接退出，敲指令没反应。
  修法两件套（已落在 `neoforge/build.gradle`）：`tasks.withType(JavaExec).configureEach { standardInput = System.in }`
  + `runs.configureEach` 里 `server` 传 `-Dterminal.jline=false`（`TerminalConsoleAppender#getTerminal()` 返回 null →
  `TerminalHandler.handleCommands` 返回 false → 原版控制台），其它 run 保持 `true` 以保留彩色输出。
  别在 `server {}` 里单独设同名 `systemProperty`——`configureEach` 后执行会覆盖它。

### 异步与异常

- 吞异常的 `return null` 会杀死整条 `CompletableFuture` 状态机；`exceptionally` 内二次 `stopWatch.stop()` 会让
  处理器自爆，导致清理/回退/日志全不执行。状态机收尾统一 try/finally（终态、清理、日志三件套）。
- 兜底逻辑必须区分"失联"与"无主/异主"；加防御锁前先证明它拦的路径真实存在，否则只带来误杀面。

## 兼容 mod 26.3 可用性（2026-11-16 调研）

> 基线：`origin/1.21`（1.21.1，NeoForge 单端，29 个 compat 模块）→ `multiloader`（26.3 双端）。
> 下表为 Modrinth API + GitHub 检索结论；「第三方移植」只收 star ≥ 5 且确有 26.3 迹象的仓库。
> 恢复兼容前先对照此表，避免在无 26.3 上游的 mod 上白做。

### 已可用（可直接迁移）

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
- **Patchouli** 最新仅 `26.1-94-beta`：当前用反射保底，等正式 26.3 构建。

### 无 26.3（上游/第三方都没有，别投入）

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

### 已恢复（2026-11-16）

按上表逐个整合完成，双端 `:neoforge:build`/`:fabric:build` 通过；软依赖全部 `compileOnly`，产物内零泄漏
（已核验 jar 内不含 `dev/emi`、`me/shedaniel`、`dev/architectury`、`com/tiviacz`、`net/lopymine`、
`com/github/ysbbbbbb`、`mcjty` 任何类）。

| mod | 落地位置 | 关键结论 |
|---|---|---|
| IronChest | 无代码 | 26.3 已走通用容器能力（`BaseContainerBlockEntity.canOpen` + `Capabilities.Item.BLOCK`/`instanceof Container`），**不恢复** 1.21 的 `IronChestType`（会引入死代码） |
| Iris（替代 Oculus） | `MaidFishingHookRenderer` 判 `IrisCompat.isInstalled()`；`FabricIrisCompat`（与 `NeoForgeIrisCompat` 对称） | 删除 `OculusCompat`；modid 探测 `oculus` → `iris` |
| TheOneProbe | `common/compat/top/TopProviders`、`neoforge/compat/top/NeoForgeTopPlugin`（IMC `getTheOneProbe`）、`fabric/compat/top/FabricTopPlugin`（`theoneprobe` entrypoint） | 不恢复无消费者的 `AddTopInfoEvent` |
| Simple Hats | `common/compat/simplehats/SimpleHatsCompat` | Bedrock 与 Gecko 变换不同，拆 `submitBedrock`/`submitGecko`；`extract` 必须传 `LivingEntity`（`updateForLiving` 会解引用 `entity.level()`）；`HatItemCheck` 隔离类加载，含 `HatItemDyeable` |
| Travelers Backpack | `neoforge/compat/tbackpack/*` | 容器访问走 NeoForge 通用 `Capabilities.Item.ITEM`（`ItemAccess.forStack(stack)` 作 context，得 `ResourceHandler<ItemResource>`），**不要**引用 `getStorageForInputOutput()` 的返回类型：11.4.5 是 `inventory.handler.StorageAccessWrapper`（ItemHandler 风格）、11.4.6 改成 `inventory.StorageAccessWrapper`（`ResourceHandler` 风格），绑死任一侧都会让另一侧运行期 `NoClassDefFoundError`；能力缺失时按空容器降级。写入经能力落到物品的 `BACKPACK_CONTAINER` 组件，是持久化的；物品包名 `...items` → `...item` |
| PatPat | `common/compat/patpat/{PatPatCompat,PatPatRenderer}` | 26.3 无实体引用的 render state，改存 `EntityMaidRenderState.maidEntityId` 并用 `level.getEntity(id)` 反查；原版 `LivingEntityRenderer` 路径由 PatPat 自身 mixin 处理，TLM 只在 **GECKO** 自绘分支显式调用；**YSM 分支未注入**（26.3 YSM 渲染由外部 ModernYSM 接管，需在那边挂） |
| REI | `common/compat/rei/*`、`neoforge/compat/rei/MaidREIClientPlugin`（`@REIPluginClient`）、`fabric/compat/rei/MaidREIClientPlugin` + `rei_client` entrypoint | 只做祭坛分类/展示、工作站、排除区、折叠条目（手办/坐垫）、手办信息页；**26.3 已无合成台/熔炉背包容器 → 不再注册 transfer handler 与对应 click area**；`Display#getSerializer()` 返回 null（纯客户端展示） |
| EMI | `common/compat/emi/*`（`@EmiEntrypoint` + Fabric `emi` entrypoint 共用同一类） | 同上不含 recipe handler；`EmiRegistry` 无 `getRecipeManager()`，配方改从 `ClientAltarRecipes.get()` 取；API jar 需本地 vendoring 到 `libs/`（`link-fgfgui/emi` release 62）；手办信息页（`EmiInfoRecipe`）在启动期因 EMI 在自己 worker 线程上 `Font.split` 烘焙 CJK 字形而失败，已降级为 try/catch 跳过（见「26.3 API 语义」末条） |
| Kaleidoscope Cookery | 仅 Fabric：`fabric/compat/kaleidoscope/*` | 26.3 只有第三方 Fabric 移植（modid 仍 `kaleidoscope_cookery`）；NeoForge 端无上游 → `neoforge/compat/kaleidoscope/KaleidoscopeCompat` 保留空壳（现有接线仍引用） |

共性坑：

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
- 客户端渲染项（Simple Hats / PatPat / REI / EMI / TOP）仍需实机验证；本机 llvmpipe 无 OpenGL。

## 非本模组问题（不修，勿追）

- `Ignoring chat session ... missing Services public key`：dev 账户无安全聊天密钥。
- 专用服务器刷 `[REI] Failed to fill display for recipe: ...`：26.3 的 REI（最新就是 `26.3.824`，Modrinth 无更新）
  **服务端 display 生成已坏**，与 TLM 无关。对照实验：只装 REI + architectury 跑 Fabric 专用服务器，仍对 279 条
  `minecraft:brewing/*` 报错（26.3 把酿造改成 datapack 配方类型，REI 没有对应 serializer）；NeoForge 更严重——
  `DefaultRuntimePlugin.registerEntryTypes` 引用 `net.minecraft.client.player.LocalPlayer`，26.3 移除 `@OnlyIn`
  运行时裁剪（见 `OnlyInWarningsHandler` 的 ERROR）后客户端代码在服务端执行，整条 display 流程抛
  `NoClassDefFoundError`，连 2038 条原版配方一起失败。解法：**服务端 mods 里不要放 REI**（客户端配方查看不受影响，
  REI 缺服务端时会本地生成 display；TLM 的 REI 插件是 `@REIPluginClient`，纯客户端）。
- `Requested post effect does not exist: minecraft:end_of_frame`：全仓零引用，疑其它 mod/dev 渲染管线。
- 卸载 Jade 后进旧存档报 `Failed to parse saved data for 'SavedDataType[minecraft:game_rules]': Unknown registry
  key ... jade:max_position_deviation`：该规则由 Jade 自己注册，存档 `data/minecraft/game_rules.dat` 在装 Jade
  时写入；26.3 `GameRuleMap.CODEC`（`dispatchedMap` over `BuiltInRegistries.GAME_RULE`）解不出该键 →
  `SavedDataStorage#readSavedData` 用 `resultOrPartial` 打 ERROR 并**保留部分结果**（其余规则不丢）。文件仅在
  gameRules 变脏时才重写（`collectDirtyTagsToSave` 过滤 `isDirty`），故 ERROR 每次进档重复；任一次 `/gamerule`
  改动即可清掉残留键。
- Jade `potion_effects` 不显示：`/effect give ... true` 的 hideParticles 让 `visible=false`，被 Jade `streamData`
  的 `MobEffectInstance::isVisible` 过滤（全局现象，僵尸同现）。tooltip 中"主人/装备/效果"三块是 Jade 原生
  provider，与 TLM 无关。
- Jade 女仆 tooltip 标题显示成裸注册名 `touhou_little_maid:maid`：**Jade 配置**里 `jade.object_name` 被关掉
  （`config/jade/jade.json` 的 `"object_name": false`），标题行实际来自 debug 插件的 `RegistryNameProvider`
  （`"registry_name": "ADVANCED_TOOLTIPS"` 且开了 F3+H 才显示）。打开「对象名称」后标题恢复为模型名
  （如 `geckolib:winefox_magical` → 「魔法酒狐」）。与 `MaidMiscManager#getTypeName()` 无关，勿改。
- Jade 的 `Loot Table: <id>` 行英文标签：键 `jade.lootTable` 在 Jade 26.3.x 的 `zh_cn.json` 里缺失（`en_us` 有），
  是 Jade 的翻译缺口；不能靠往 jar 里塞 `assets/jade/lang/zh_cn.json` 补——同路径语言文件会整文件覆盖 Jade 的
  版本，反而丢掉其它翻译。该行由 debug 插件 `EntityLootTableProvider` 输出，可在 Jade 配置里关 `loot_table`。

## Minecraft 26.3 API 速查（26.2 → 26.3 差异）

迁移已完成，此节保留作为写 26.3 代码时的差异对照表。参考：NeoForge primer `primers/26.3/index.md`、Fabric blog
post `fabricmc.net/2026/09/15/263.html`、Minecraft Wiki 的 Java Edition 26.3 条目。对照反编译源码时用官方
（Mojang）名。

### Versions and packs

- Java 25; NeoForge `26.3.0.101`; ModDevGradle `2.0.148`; Fabric Loom `1.19.3` + Gradle `9.8.2` + Loader `0.19.5`
  （本项目实际值以 `gradle.properties` 为准）。
- Protocol 777, data version 5023, resource pack format 97.1, datapack format 121.0.

### Client / rendering (largest change)

- LWJGL now uses SDL instead of GLFW. Input codes changed:
  - Key mappings must use `InputConstants` (or `SDLScancode`), never hardcoded GLFW ints.
  - `KeyEvent#key` is now an SDL scancode; `scancode` was renamed to `keycode` (SDL keycode).
  - `MouseButtonInfo#button` uses `SDLMouse#SDL_BUTTON_*`; modifiers are an `SDLKeycode#SDL_KMOD_*` mask.
  - Custom text inputs must notify `TextInputManager` (`Minecraft#onTextInputFocusChange` /
    `textInputManager().onTextInputFocusChange`) from `GuiEventListener#setFocused`, otherwise SDL text input desyncs.
- Blaze3d render API split into Renderpearl (`com.mojang.renderpearl.api/backend/frontend`).
  `RenderSystem#outputColorTextureOverride` and `outputDepthTextureOverride` were removed; use `RenderPass` +
  `FeatureRenderDispatcher#prepareFrame`/`renderAllFeatures`.
- Shaders: `#moj_import` → `#include`; `in`/`out` need explicit `layout(location = N)`; most vanilla shaders require
  `GL_ARB_separate_shader_objects`; new `RENDERPEARL_*` macros.
- New OIT (improved transparency), feature phase changes, palette metadata, item quad and crumbling-overlay submission
  changes.

### Registries and data components

- Loot tables, loot conditions/functions, advancements, recipes, slot sources and context int/float providers are now
  reloadable datapack registries (`RegistryDataLoader#RELOADABLE_REGISTRIES`); most `ResourceKey`/direct references
  became `Holder`/`HolderSet`.
- Datagen rewritten around `SingleRegistryBootstrap` / `MultiRegistryBootstrap` +
  `RegistriesDatapackGenerator#forReloadableLayer`:
  - `AdvancementProvider` takes `List<AdvancementSubProvider$Factory>`; `AdvancementSubProvider` is abstract and takes
    the `BootstrapContext`.
  - `LootTableProvider` uses `LootTableSubProvider$Factory`; `LootTableSubProvider#generate` → no-arg `run` with a
    stored `LootTableSubProvider$Context#accept`.
  - `RecipeProvider` takes recipe + advancement `BootstrapContext`s; `RecipeProvider$Runner` is gone.
  - `ContextAwarePredicate` removed; use `Holder<LootItemCondition>`.
- Fuel, composting and brewing fuel are item components now: `COMPOSTABLE`, `COOKING_FUEL`, `BREWING_FUEL`
  (`CookingFuel`, `Compostable`, `BrewingFuel`), values are int/float providers.
- Brewing recipes are datapack recipes (`minecraft:brewing` type); `FabricPotionBrewingBuilder`-style APIs are gone.
- New `block_transformer` datapack registry + `BLOCK_TRANSFORMER` item component (tilling, path flattening, stripping,
  wax scraping); Fabric's `StrippableBlockRegistry`/`TillableBlockRegistry`/`FlattenableBlockRegistry` removed.
- Other new components: `villager_food`, `mob_visibility`, `interact_animation`, `sign_text_front/back`, `waxed`,
  `cushion/color`, `provides_pottery_pattern`.
- Number providers split into int/float providers, many new math providers, and can be registered
  (`context_int_provider`, `context_float_provider`); block state providers, structure placements and placement
  modifiers are registered by `MapCodec` directly (`…Type` registries removed, `type()` → `codec()`).
- `Block#codec` and the `block_type` registry were removed entirely.
- `Feature` + `ConfiguredFeature` + `FeatureConfiguration` merged into one `Feature` interface:
  `BuiltInRegistries.FEATURE` → `FEATURE_TYPE`, `Registries.CONFIGURED_FEATURE` → `FEATURE` (`worldgen/feature`), and
  the `config` wrapper is inlined. Configured carvers merged similarly.
- Surface rules → material rules: `SurfaceRules` → `MaterialRules`, `SurfaceSystem` → `MaterialSystem`,
  `SurfaceRules$RuleSource` → `MaterialRule`, `compile` → `RuleEvaluator`/`MaterialRuleContext`,
  `MATERIAL_RULE`/`MATERIAL_CONDITION` registries plus `_TYPE` registries.
- Environment attributes: `gameplay/natural_mob_spawns` (with `overlay` modifier and spawn-cost model),
  `gameplay/creature_world_gen_spawn_probability`, `gameplay/straw_bed_rule`; `append` modifier for ambient particles.

### Entity / item / misc API renames

- `Entity#hurtMarked` → `syncVelocity`; `setInvulnerable` → `setPermanentlyInvulnerable`; `calculateViewVector` /
  `calculateUpVector` are static.
- `LivingEntity` swing rework: `swinging`/`swingTime`/`attackAnim` → `swingState`; `swing(...)` →
  `swingAndResetAttackStrength` / `Mob#swingForAttack`; `getAttackAnim` → `getCurrentSwing`/`getSwingAnimation`;
  `interpolation` → `Entity#interpolationHandler` (`LinearInterpolationHandler`);
  `INVULNERABLE_DURATION` → `DAMAGE_COOLDOWN_DURATION`; `drop` takes a `Prediction`;
  `getVisibilityPercent` takes a `ServerLevel`.
- `PushReaction`: `NORMAL`→`PUSH_PULL`, `DESTROY`→`POPPED`, `BLOCK`→`IMMOVEABLE`, `IGNORE`→`IGNORE_ENTITY`,
  `PUSH_ONLY`→`PUSH`.
- `InteractionResult$SwingSource`: `CLIENT`→`PREDICTED`, `SERVER`→`SERVER_ONLY`.
- `ItemStack#hurtAndBreak` break callback takes an `ItemStack`; `getSwingAnimation` split into `getAttackAnimation` /
  `getInteractAnimation`; sign APIs take `SignTextSlot` instead of a front/back boolean.
- `StructureManager#getStructureManager` → `getStructureTemplateManager`, and structure lookups now take int
  coordinates; `NaturalSpawner` signatures take `ServerLevel`/`BlockPos`.
- `Axis.of` takes `Vector3fc` and `Axis` is no longer a functional interface; `Util$OS#openUri/openPath` →
  `Blaze3D#openUri/openPath`; `KeyDispatchDataCodec` removed; several `FriendlyByteBuf` helpers and `BlockPos` helpers
  removed.
- `/compute` and `/posteffect` commands added; `minecraft:brewing` recipe type added.
