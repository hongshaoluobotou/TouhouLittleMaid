# Touhou Little Maid

**带着女仆一起冒险、工作、生活。** 支持 Minecraft **26.3、26.4 和 26.4.1**，可使用 **Fabric 或 NeoForge**。

女仆可以跟随、战斗、耕作、钓鱼、整理物品，也可以更换模型、语音与动画；另有棋类互动、装饰和可选的 AI 对话功能。

## 运行需求

### 选择下载文件

按游戏版本和加载器选择 [Releases](https://github.com/hongshaoluobotou/TouhouLittleMaid/releases) 中的 JAR。快照下载 `-snapshot.jar`，`-sources.jar` 是源码包。

| Minecraft | Fabric 文件名标记 | NeoForge 文件名标记 |
|---|---|---|
| 26.3 | `fabric+mc26.3` | `neoforge+mc26.3` |
| 26.4、26.4.1 | `fabric+mc26.4-26.4.1` | `neoforge+mc26.4-26.4.1` |

### 安装前置

| Minecraft | Fabric Loader 最低版本 | Fabric API 参考版本 | NeoForge 参考版本 |
|---|---|---|---|
| 26.3 | 0.19.5 | `0.161.0+26.3` | `26.3.0.101` |
| 26.4 | 0.20.1 | `0.169.3+26.4` | `26.4.0.34-beta`（最低） |
| 26.4.1 | 0.20.1 | `0.170.0+26.4.1` | `26.4.1.0-beta` |

模型包放在游戏目录的 `tlm_custom_pack/`，也可使用游戏内模型下载界面。AI 对话需要自行配置服务与密钥，可能产生第三方服务费用；不配置不影响普通女仆玩法。

## 模组联动


本分支的[源码仓库](https://github.com/hongshaoluobotou/TouhouLittleMaid)

| 模组 | fabric-26.3 | neoforge-26.3 | fabric-26.4 | neoforge-26.4 | 备注 |
|---|:---:|:---:|:---:|:---:|---|
| ModernYSM | ✓ | ✓ | ✓ | ✓ | 使用配套分支。26.4 双端已实测女仆换装、动画轮盘和多人同步 · [Releases](https://github.com/hongshaoluobotou/ModernYSM/releases) · [源码](https://github.com/hongshaoluobotou/ModernYSM) |
| Jade | ✓ | ✓ | ✓ | ✓ | 女仆信息、装备与物品存储提示 · [Modrinth](https://modrinth.com/mod/jade) · [源码](https://github.com/Snownee/Jade) |
| The One Probe | ✓ | ✓ | — | — | 女仆状态提示 · [Modrinth](https://modrinth.com/mod/the-one-probe) · [源码](https://github.com/McJtyMods/TheOneProbe) |
| JEI | — | ✓ | — | ✓ | 祭坛配方、用途与界面支持。TLM 仅在 NeoForge 注册 JEI 插件 · [Modrinth](https://modrinth.com/mod/jei) · [源码](https://github.com/mezz/JustEnoughItems) |
| REI | ✓ | ✓ | — | — | 祭坛配方、工作站、界面避让、手办信息；不含旧版合成台／熔炉自动填充 · [Modrinth](https://modrinth.com/mod/rei) · [源码](https://github.com/shedaniel/RoughlyEnoughItems) |
| EMI（社区版） | ✓ | ✓ | ✓ | ✓ | 祭坛配方与界面，手办文字页可能跳过。26.3 用社区版 #62，26.4 用 [#65](https://github.com/link-fgfgui/emi/releases/tag/65) · [社区 Releases](https://github.com/link-fgfgui/emi/releases) · [26.3 源码](https://github.com/link-fgfgui/emi/tree/26.3) |
| Cloth Config | ✓ | ✓ | ✓ | ✓ | 可视化配置界面，Fabric 版已内置 · [Modrinth](https://modrinth.com/mod/cloth-config) · [源码](https://github.com/shedaniel/ClothConfig) |
| Simple Hats | ✓ | ✓ | — | — | Bedrock / Gecko 女仆帽子；YSM 不作同等保证 · [Modrinth](https://modrinth.com/mod/simple-hats) · [源码](https://github.com/fonnymunkey/SimpleHats) |
| PatPat | ✓ | ✓ | — | — | Gecko 自绘摸头已接入，YSM 自绘分支未接入 · [Modrinth](https://modrinth.com/mod/patpat) · [源码](https://github.com/LopyMine/PatPat) |
| Iris | ✓ | — | ✓ | — | 光影兼容处理，效果依光影包与环境而定 · [Modrinth](https://modrinth.com/mod/iris) · [源码](https://github.com/IrisShaders/Iris) |
| Inventory Profiles Next | ✓ | ✓ | — | — | 女仆界面适配 · [Modrinth](https://modrinth.com/mod/inventory-profiles-next) · [源码](https://codeberg.org/Inventory-Profiles-Next-Mod/IPN) |
| Curios | — | ✓ | — | ✓ | 女仆饰品槽；不代表 Accessories / Trinkets 已适配 · [Modrinth](https://modrinth.com/mod/curios) · [源码](https://github.com/TheIllusiveC4/Curios) |
| Sophisticated Backpacks | — | ✓ | — | — | 背包识别与相关交互 · [Modrinth](https://modrinth.com/mod/sophisticated-backpacks) · [源码](https://github.com/P3pp3rF1y/SophisticatedBackpacks) |
| Traveler's Backpack | — | ✓ | — | — | 通过平台能力访问背包；能力缺失时按空容器处理 · [Modrinth](https://modrinth.com/mod/travelersbackpack) · [源码](https://github.com/Tiviacz1337/Travelers-Backpack) |
| Aquaculture 2 | — | ✓ | — | — | 女仆钓鱼系统联动 · [Modrinth](https://modrinth.com/mod/aquaculture) · [源码](https://github.com/TeamMetallurgy/Aquaculture) |
| Farmer's Delight Refabricated | ✓ | — | ✓ | — | 方块食物识别；NeoForge 专用实现未恢复 · [Modrinth](https://modrinth.com/mod/farmers-delight-refabricated) · [源码](https://github.com/MehVahdJukaar/FarmersDelightRefabricated) |
| Kaleidoscope Cookery Refabricated | ✓ | — | — | — | 作物处理；使用 Fabric 社区移植版 · [Modrinth](https://modrinth.com/mod/kaleidoscope-cookery-refabricated) · [移植源码](https://github.com/NightEpiphany/KaleidoscopeCookery-Refabricated) |
| Iron Chests（26.3 社区版） | ✓ | ✓ | — | — | 通用容器访问；需 Iron Core 前置，不要误下旧上游版 · [社区 Releases](https://github.com/4nner/IronChests/releases) · [移植源码](https://github.com/4nner/IronChests) |
| KubeJS | — | — | — | — | 旧版专用联动未恢复 · [Modrinth](https://modrinth.com/mod/kubejs) · [源码](https://github.com/KubeJS-Mods/KubeJS) |
| Rhino | — | — | — | — | 旧版专用联动未恢复 · [Modrinth](https://modrinth.com/mod/rhino) · [源码](https://github.com/KubeJS-Mods/Rhino) |
| Carry On | ✓ | ✓ | ✓ | ✓ | 双手空闲时按搬运键右击公主抱，手持普通物品时 Shift + 右击切换坐姿，支持第一、第三人称。见[联调说明](docs/maintenance/compat.md#carry-on) |
| TaCZ（仅第三方移植） | ✓ | ✓ | ✓ | — | 女仆持枪、自动换弹、友伤保护与模型动画。Fabric 26.4 和 26.4.1 请安装对应的 TaCZ Refabricated R1 发布包。见[移植版与联调命令](docs/maintenance/compat.md#tacz-联调) |
| Superb Warfare | — | — | — | — | 旧版专用联动未恢复 · [Modrinth](https://modrinth.com/mod/superb-warfare) · [源码](https://github.com/Mercurows/SuperbWarfare) |
| Just More Cakes! | — | — | — | — | 旧版专用联动未恢复 · [Modrinth](https://modrinth.com/mod/just-more-cakes) · [源码](https://github.com/MincraftEinstein/JustMoreCakes) |
| Create / Ponder | — | — | — | — | 旧版专用联动未恢复 · [Modrinth](https://modrinth.com/mod/create) · [Create 源码](https://github.com/Creators-of-Create/Create) · [Ponder](https://github.com/Creators-of-Create/Ponder) |
| Immersive Melodies | — | — | — | — | 旧版专用联动未恢复 · [Modrinth](https://modrinth.com/mod/immersive-melodies) · [源码](https://github.com/Luke100000/ImmersiveMelodies) |
| Patchouli（26.3 社区版） | ✓ | ✓ | — | — | 26.3 双端已实测开书、创造栏书籍、祭坛配方页和多方块预览。社区版 `94+port.2` 的 Fabric 包要求 Fabric API ≥ 0.163.0 · [社区 Releases](https://github.com/gabmaybelle/patchouli/releases) · [移植源码](https://github.com/gabmaybelle/patchouli/tree/26.3) · [官方 Modrinth（非此移植）](https://modrinth.com/mod/patchouli) |
| Sodium | — | — | — | — | 专用顶点加速桥接未恢复，不等于禁止共存 · [Modrinth](https://modrinth.com/mod/sodium) · [源码](https://github.com/CaffeineMC/sodium) |
| Embeddium | — | — | — | — | 专用顶点加速桥接未恢复，不等于禁止共存 · [Modrinth](https://modrinth.com/mod/embeddium) · [源码](https://github.com/FiniteReality/embeddium) |
| Oculus | — | — | — | — | 旧光影联动不沿用，改用 Iris · [Modrinth](https://modrinth.com/mod/oculus) · [源码](https://github.com/Asek3/Oculus) |
| Accessories | — | — | — | — | 不等同于 NeoForge Curios 支持 · [Modrinth](https://modrinth.com/mod/accessories) · [源码](https://github.com/wisp-forest/accessories) |
| Trinkets | — | — | — | — | 不等同于 NeoForge Curios 支持 · [Modrinth](https://modrinth.com/mod/trinkets) · [源码](https://github.com/emilyalexandra/trinkets) |

<details>
<summary><strong>fabric-carpet 系列适配</strong></summary>

乱写的
| 模组 | fabric-26.3 | neoforge-26.3 | fabric-26.4 | neoforge-26.4 | 备注 |
|---|:---:|:---:|:---:|:---:|---|
| Carpet | ✓ | — | ✓ | — | 26.3 用 `26.3+v260915`，26.4 用 `26.4+v261209` · [源码／发布](https://github.com/gnembon/fabric-carpet) |
| TIS Addition | ✓ | — | ✓ | — | 26.3 用 `1.84.0`，26.4 用 `1.85.0` · [源码／发布](https://github.com/TISUnion/Carpet-TIS-Addition) · [官网](https://carpet.tis.world) |
| AMS Addition | ✓ | — | ✓ | — | 26.3 用 `26.3`，26.4 用 `26.4` · [源码／发布](https://github.com/Minecraft-AMS/Carpet-AMS-Addition) · [官网](https://minecraft-ams.github.io/carpetamsaddition/) |
| GUGU Addition | ✓ | — | — | — | 26.3 用 `1.1.3` · [Modrinth](https://modrinth.com/mod/carpet-gugu-addition) · [源码](https://github.com/DaCong114514qwq/Carpet-GUGU-Addition) |
| Gugle Carpet Addition | ✓ | — | — | — | 26.3 用 `2.12.8+build.97`（包装版） · [项目](https://github.com/Gu-ZT/gugle-carpet-addition) · [包装器源码](https://github.com/Cjsah/ModWrapper) |
| Ayaka Addition | ✓ | — | — | — | 26.3 用 `0.24.0` · [源码／发布](https://github.com/AyakaCraft/Carpet-Ayaka-Addition) |
| Extra Extras | ✓ | — | — | — | 26.3 用 `26.3-1.4.2` · [源码／发布](https://github.com/Thedustbustr/Carpet-Extra-Extras) |
| Ice Addition | ✓ | — | ✓ | — | 26.3 用 `3.6.3`，26.4 用 `3.7.1` · [源码／发布](https://github.com/Ice2974/Carpet-Ice-Addition) |
| IGNY Addition | ✓ | — | — | — | 26.3 用 `1.21.1` · [源码／发布](https://github.com/liuyuexiaoyu1/Carpet-Igny-Addition) |
| Org Addition | ✓ | — | ✓ | — | 26.3 用 `1.46.0`，26.4 用 `1.47.0` · [源码／发布](https://github.com/fcsailboat/Carpet-Org-Addition) |
| PRY Addition | ✓ | — | ✓ | — | 26.3 用 `1.3.1`，26.4 用 `1.3.5` · [源码／发布](https://github.com/brokeyuan/Carpet-PRY-Addition) |
| ROF Addition | ✓ | — | — | — | 26.3 用 `1.6.4.1` · [源码／发布](https://github.com/Melationin/ROF-Carpet-Addition) |
| REMS Addition | ✓ | — | — | — | 26.3 用 `1.3.33` · [源码／发布](https://github.com/Hure-herd/REMS-Carpet-Addition) |
| Crystal Carpet Addition | ✓ | — | ✓ | — | 26.3 用 `1.15.0+mc26.3`，26.4 用 `1.15.1+mc26.4` · [Modrinth](https://modrinth.com/mod/crystalcarpetaddition) · [源码](https://github.com/Crystal0404/CrystalCarpetAddition) |
| Aji Addition | ✓ | — | ✓ | — | 26.3 用 `2.3.0`，26.4 用 `2.4.0` · [Modrinth](https://modrinth.com/mod/carpet-aji-addition) · [源码](https://github.com/aji110905/Carpet-Aji-Addition) |
| FGA Addition | ✓ | — | ✓ | — | 26.3 用 `1.7.1`，26.4 用 `1.10.1` · [源码／发布](https://github.com/halfkite/Carpet-FGA-Addition) |

</details>

## 安装注意事项

- REI 建议只放客户端，放服务器日志会不美观
- REI / EMI 的支持范围以祭坛等现存界面为准，旧版本已移除的容器功能不会凭安装配方查看器恢复。
- 模型、帽子、摸头、光影等视觉组合实际进游戏尚未全验证；出BUG，请提issue

## 一些摘要

- GLFW → SDL3
- 直接 OpenGL 状态调用 → Minecraft Blaze3D / RenderPipeline
- 即时绘制 → extract / submit：模型、特效与 GUI 适配新渲染提交方式。
- 用preprocessor共享逻辑与加载器适配，不过后面可能会改 https://github.com/jaredlll08/MultiLoader-Template 因为preprocessor多版本折腾起来太麻烦了。Fabric 和 NeoForge 共用核心代码，各自构建 26.3 和 26.4-26.4.1 两份产物。
