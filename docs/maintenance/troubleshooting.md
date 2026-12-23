# 开发环境与运行时排障

[返回仓库指南](../../AGENTS.md)

## 开发正常，发布包加载失败

- Minecraft 26.4 和 26.4.1 使用同一加载器的 `+mc26.4-26.4.1` 模组 JAR。安装前先移出旧 TLM JAR，每个实例保留一份。加载器及前置按实际游戏版本安装，参见 [README](../../README.md#运行需求)。
- `IncompatibleClassChangeError` 或 `IllegalAccessError`：检查最终 jar 中的访问配置。Fabric 的 Loom 在开发时可直接应用 AW，生产环境依赖 `fabric.mod.json` 的 `"accessWidener": "touhou_little_maid.accesswidener"`。NeoForge 检查 `neoforge.mods.toml` 的 `[[accessTransformers]]` 和对应 AT。
- 默认模型缺失：开发环境的类与资源可能在不同目录，生产环境的模组路径可能是 jar 文件。复用 `NeoForgeModResources#copyFolder` 的 `getContents().visitContent(prefix, visitor)`，回调名称包含前缀。Fabric 遍历 `ModContainer#getRootPaths()`。
- 专用服务器出现 `NoClassDefFoundError: net/minecraft/client/...`：从栈中定位服务端加载的兼容类，检查方法签名、类型判断和静态初始化，参见[软依赖隔离](compat.md)。

## NeoForge 控制台刷屏或无法输入

`runServer` 连续打印 `> > >` 或无法接收命令时，检查 [gradle/neoforge.gradle](../../gradle/neoforge.gradle) 的两处设置。

1. `JavaExec` 用 `standardInput = System.in` 接入标准输入。默认空流会让 JLine 忙等或让原版控制台线程退出。
2. 在 `runs.configureEach` 按名称为 `server` 设置 `terminal.jline=false`，其余运行配置保留 `true`。单独写在 `server {}` 中的同名属性会被后执行的 `configureEach` 覆盖。

## 已知外部问题（26.3）

症状和条件吻合时，按下列结论处理，避免修改 TLM 逻辑。

- `Ignoring chat session ... missing Services public key`：dev 账户无安全聊天密钥。
- 专用服务器刷 `[REI] Failed to fill display for recipe: ...`：26.3 的 REI（最新就是 `26.3.824`，Modrinth 无更新）
  **服务端 display 生成已坏**，与 TLM 无关。对照实验：只装 REI + architectury 跑 Fabric 专用服务器，仍对 279 条
  `minecraft:brewing/*` 报错（26.3 把酿造改成 datapack 配方类型，REI 没有对应 serializer）；NeoForge 更严重——
  `DefaultRuntimePlugin.registerEntryTypes` 引用 `net.minecraft.client.player.LocalPlayer`，26.3 移除 `@OnlyIn`
  运行时裁剪（见 `OnlyInWarningsHandler` 的 ERROR）后客户端代码在服务端执行，整条 display 流程抛
  `NoClassDefFoundError`，连 2038 条原版配方一起失败。解法：**服务端 mods 里不要放 REI**（客户端配方查看不受影响，
  REI 缺服务端时会本地生成 display；TLM 的 REI 插件是 `@REIPluginClient`，纯客户端）。
- `Requested post effect does not exist: minecraft:end_of_frame`：全仓零引用，疑其它 mod/dev 渲染管线。

### Jade 配置与旧存档

- 卸载 Jade 后进旧存档报 `Unknown registry key ... jade:max_position_deviation`。
  该规则由 Jade 自己注册，存档 `data/minecraft/game_rules.dat` 在装 Jade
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
