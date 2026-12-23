# Touhou Little Maid 仓库指南

## 工作约定

- 默认用简体中文回复。代码、命令、标识符、日志和 API 名保留原文。
- 迁移只还原上游功能。收尾时移除临时探针和调试命令（如 `/tlm jade_probe`）。
- 子代理并发最多 7 个。子代理只能执行只读 Git 命令，禁止 `stash`、`commit`、`checkout`、`reset` 等写操作。
- 禁止优化或重构 vendored 目录 `geckolib3/`、`molang/`、`api/game/`、`api/client/decoder/`。
- 原版源码在 `/tmp/opencode/mc_merged/`（Mojang 名反编译）和 `/tmp/opencode/mc-src/`。禁止 `find /`。

按任务查阅专题文档：

- [可选模组兼容](docs/maintenance/compat.md) · 接入方式、依赖隔离、26.3 移植记录与上游版本
- [Minecraft 26.3 API](docs/maintenance/minecraft-26.3.md) · 实体承伤与移动、渲染线程、输入、注册表和 API 更名
- [运行时排障](docs/maintenance/troubleshooting.md) · 发布包、默认模型、服务端控制台、REI 与 Jade 已知问题

## 改动放在哪里

模组 ID 为 `touhou_little_maid`，Java 基包为 `com.github.tartaricacid.touhoulittlemaid`。
四个构建目标为 `fabric-26.3`、`neoforge-26.3`、`fabric-26.4`、`neoforge-26.4`。
两个 `26.4` 目标各自覆盖 Minecraft 26.4 和 26.4.1，项目名、任务路径和运行目录均使用 `26.4`。
根目录的 [gradle.properties](gradle.properties) 保存模组信息和公共构建配置。Minecraft 与加载器版本写在各目标自己的 `gradle.properties`，每个目标使用相同的属性名。共用的依赖声明由 [加载器脚本](gradle/) 读取。

| 改动 | 源文件位置 |
| --- | --- |
| 共享逻辑 | `common/src/main/java/`，禁止导入 `net.neoforged` 或 `net.fabricmc`。`common/` 是源码目录，不是 Gradle 子项目 |
| 加载器逻辑 | `fabric-26.3/src/main/java/` 或 `neoforge-26.3/src/main/java/`，同一加载器的两个版本共用 |
| 版本差异 | 小范围沿用 `//#if MC<260400`、`//#else`、`//#endif`，包括差异 import。两端共用的整文件覆盖放在 `common/src/main/java263/` 或 `common/src/main/java264/`。仅供某个 26.4 加载器目标使用的 Java 文件放进该目标的 `src/main/java/` |
| 手写资源 | `common/src/main/resources/` 放共享资源。加载器的 Mixin 配置、`META-INF/services/` 等放在对应 26.3 模块的 `src/main/resources/`，26.4 会复用 |
| 版本专属资源 | 各目标单独维护 Fabric 的 `fabric.mod.json` 和 `.accesswidener`，或 NeoForge 的 `META-INF/neoforge.mods.toml` 和 `META-INF/accesstransformer.cfg` |
| 回归测试 | 四个目标共用 `common/src/regressionTest/java/`，两个 Fabric 目标还共用 `fabric-26.3/src/regressionTest/java/` |

[预处理脚本](gradle/preprocess.gradle) 只预处理 Java。覆盖文件按相对路径整份替换基础文件，改基础文件前先检查同路径覆盖。
不要直接改 `build/preprocessed/`、注解处理器输出或 datagen 产物。

## 构建与验证

在仓库根目录使用 Wrapper，Windows 将 `./gradlew` 换成 `.\gradlew.bat`。优先使用 Gradle toolchain，模组用 Java 25，代码生成器用 Java 21。

| 目标 | 命令 |
| --- | --- |
| 全部回归测试、检查、构建 | 按需运行 `./gradlew test`、`./gradlew check` 或 `./gradlew build` |
| 单目标验证 | `./gradlew :fabric-26.4:build`，可替换为任一目标及其 `compileJava`、`test`、`check` 任务 |
| 客户端或专用服务器 | `./gradlew :fabric-26.3:runClient`、`./gradlew :neoforge-26.3:runServer`，运行目录为 `run/<目标>/client` 或 `run/<目标>/server` |
| 数据生成 | `./gradlew :neoforge-26.3:runData` 或 `./gradlew :neoforge-26.4:runData` |
| 代码生成器 | `./gradlew :maid-manager-codegen:build` |
| 本地发布 | `./gradlew :neoforge-26.3:publishToMavenLocal`，按需替换目标 |
| 对齐 [CI](.github/workflows/gradle-publish.yml) | `./gradlew build runGameTestServer --build-cache --parallel` |

按改动覆盖受影响的版本和加载器。共享代码涉及四个目标，加载器基础源码涉及该加载器的两个版本。

- 改软依赖的客户端与服务端隔离后，必须实跑 `./gradlew :neoforge-26.3:runServer`。检查服务端可达类的签名、静态初始化和 `instanceof`，避免加载客户端类型。
- 改元数据或资源后，构建受影响目标并检查最终 jar 的模组描述、AW/AT、Mixin 配置和服务声明。Fabric 的 `accessWidener` 和 NeoForge 的 `[[accessTransformers]]` 必须指向包内文件。
- 两个 NeoForge 目标都对 `compileJava` 禁用 up-to-date 跳过，以重新生成 refmap。

## 双端接线

| 职责 | NeoForge | Fabric |
| --- | --- | --- |
| 公共入口与注册 | `TouhouLittleMaidNeoForge#initRegister`、`neoforge/init/Init*` | `TouhouLittleMaidFabric`、`Fabric*Registrations` |
| 客户端 | `TouhouLittleMaidClient`、`client/` | `TouhouLittleMaidFabricClient`、`FabricClientHooks`、`FabricClientEvents` |
| 登录与事件 | `EnterServerEvent`、`MaidEventBridge`、`MaidEventBusRegistry` | `FabricServerEvents`、`ServerPlayConnectionEvents.JOIN` |
| 网络注册 | `NeoForgeNetworkRegistration`、`RegisterPayloadHandlersEvent` | `FabricNetworkRegistration`、`PayloadTypeRegistry`、`ServerPlayNetworking`、`ClientPlayNetworking` |
| 客户端收包 | `NeoForgeClientPacketHandlers` | `FabricClientPacketHandlers` |

- 平台差异通过 `Platform.get()` 和 `IPlatformHelper` 委派。两端实现为 `NeoForgePlatformHelper` 和 `FabricPlatformHelper`，经 `META-INF/services` 注册。
- 共享定义放在 `common/.../init/Init*`。区分注册阶段的 `CommonInit.bootstrap()` 与公共初始化的 `CommonInit.commonSetup()`。改客户端初始化、首次登录奖励或数据包重载监听时逐端核对入口，Fabric 重载见 `FabricDataPackReloadListeners`。
- `NetworkHandler` 只负责发送。新增 payload 时逐端核对方向、`TYPE`、`STREAM_CODEC`、`handle` 和客户端处理器。
- 注册 ID 使用两端可复现的常量。实体数据序列化器通过 `IEntityHelper#registerDataSerializer` 显式传 ID，禁止使用 `identityHashCode`、随机数或时间戳。附加数据键走 `IAttachmentHelper.attachmentsNbtKey()`。
- 注册后核对原版派生索引。Fabric 的 POI 必须通过 `PoiHelper.register` 填充 `PoiTypes.TYPE_BY_STATE`，否则女仆找不到床、棋盘或餐桌。

## 生成与打包

- 产物在各目标的 `build/libs/` 下。两个共用目标的 `minecraft_version_label=26.4-26.4.1` 用于主包、源码包和 Maven 发布版本。`minecraft_version` 决定实际的构建依赖与联调环境。
- 四个 Maven 坐标均发布主包和 `-sources.jar`。Fabric 的 `build/shadow/` 仅存放供 Loom 合并的中间包。
- 缺少 `MaidManagers`、`MaidManagerBootstrap`、`MaidManagerHost` 时运行目标的 `compileJava`。`MaidManagerDefGenerator` 读取 `@MaidManagerDef`，写入目标的 `build/generated/sources/annotationProcessor/java/main/`。
- 数据提供器放在 `datagen/`，运行时重载逻辑放在 `datapack/`。26.3 的 `runData` 写入 `common/src/generated/resources/`，26.4 写入根目录的 `build/generated/resources/26.4/`。26.4 缺少生成的 `immune_to_freezing.json` 时回退到共享数据，并在处理资源时重命名防冻标签。
- 新增物品标签时同步补齐 `zh_cn.json` 和 `en_us.json` 的 `tag.item.<namespace>.<path>`，路径中的 `/` 换成 `.`。
- 26.3 的 `GlobalLootModifierProvider` 逐条生成带 `type` 的 `data/<ns>/loot_modifiers/<name>.json`。迁移旧数据时移除残留的 `data/neoforge/loot_modifiers/global_loot_modifiers.json`，避免 `No key type in MapLike[...]`。
- 两端用 `shadowJar` 把 `mcLib` 重定位到 `com.github.tartaricacid.touhoulittlemaid.libs.*`。软依赖禁止混入发布包。NeoForge 的 `assemble` 依赖 `shadowJar`，Fabric 的 Loom `jar` 内联合并 `build/shadow/` 的产物。保留类完整性与服务声明校验，`sourcesJar` 排除模组元数据和服务声明。

## 行为与异常处理

- 修改实体、渲染或输入前查阅 [26.3 API 约束](docs/maintenance/minecraft-26.3.md)。女仆减伤复用 `MaidDamagePipeline`，护甲、魔抗、吸收和扣血交给原版 `LivingEntity#actuallyHurt`。
- `CompletableFuture` 异常路径要保留终态、清理和日志。避免用 `return null` 吞异常或重复调用 `stopWatch.stop()`，收尾用 `try/finally`。
- 兜底逻辑区分失联、无主和异主。添加防御锁前先确认要拦截的路径确实存在。
