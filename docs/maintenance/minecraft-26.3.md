# Minecraft 26.3 API 速查（26.2 → 26.3 差异）

[返回仓库指南](../../AGENTS.md)

本文记录 26.2 → 26.3 的迁移差异。查找原版实现时使用 Mojang 名。涉及 26.4 时，另行核对该目标的 API 和源码覆盖文件。

参考 NeoForge primer `primers/26.3/index.md`、[Fabric 26.3 公告](https://fabricmc.net/2026/09/15/263.html) 和 Minecraft Wiki 的 Java Edition 26.3 条目。

## 本项目的实现约束

- API 移除后的"编译通过式替换"必须核对语义等价（`stack.canEquip` → `LivingEntity#isEquippableInSlot`，基于
  `EQUIPPABLE` 组件槽位匹配）。
- 实体自驱移动（`Entity#move(MoverType.SELF)`）必须覆写 `getMoveSimulationType()`（双端模拟用
  `SERVER_AND_CLIENT`，对照原版 `ItemEntity`/`ExperienceOrb`），否则 dev 环境 `IS_RUNNING_IN_IDE` 断言崩溃。
- 女仆承伤复用原版 `LivingEntity#actuallyHurt`（`EntityMaid` 只调 `super`），模组减伤
  （`MaidHurtEvent` → 饰品 `onInjured` → `MaidDamageEvent`）抽在加载器无关的
  `MaidDamagePipeline#applyModDamageReductions`，注入点都是"护甲/魔抗之后、吸收之心之前"：
  NeoForge 用 `LivingDamageEvent.Pre` 监听器（`EventPriority.HIGH`，早于 curios 默认优先级），
  Fabric 用 `LivingEntityDamageMixin` 在 `getDamageAfterMagicAbsorb` 的 `RETURN` 注入
  （Fabric 无扣血前改伤害事件）。护甲/魔抗/吸收/扣血都交还原版，别再手写复刻 `actuallyHurt`。
- 实体构造期约束：`defineSynchedData` 由 `Entity` 构造器调用，此时子类字段（`LivingEntity.equipment` 等）尚未
  初始化——只能写常量，禁止调用 `isInvulnerable()` 这类可被第三方 mixin 改写的状态方法（libjf-data-v0 注入
  `isInvulnerable → getItemBySlot` 后直接 NPE）。

## 渲染与模型

- 纹理/GL 注册必须在渲染线程（`Minecraft#execute` 投主线程）；异步线程里注册会无声挂死，且零日志。
- submit-node 渲染重写后，"条件分支里的 `submitModel`"外移必须确认无条件主路径仍在（曾整段丢失 → 方块透明，
  只剩挖掘裂纹层）。
- 模型烘焙对每个模型强制解析 `particle` 槽；26.3 已无 `builtin/entity`，`minecraft:special` 物品的 base 模型须是
  普通模型 + 显式 `textures.particle`，贴图落在 `textures/item`（items 图集）或 `textures/block` + blocks 图集
  single 源内（对照原版 `item/template_chest|skull`）。
- 非渲染线程禁止触达字体：`Font#split/width` 会按需烘焙字形（`UnihexProvider$Glyph.bake` →
  `FrontendCommandEncoder.writeToTexture`），26.3 要求此时没有打开的 render pass。EMI 的 `EmiInfoRecipe`
  构造器会立即 `Font.split`，而 EMI 在**自己的 worker 线程**上跑插件注册 → 启动期撞上加载界面的 pass 就抛
  `IllegalStateException: Close the existing render pass before performing additional commands`，整条插件注册
  中断（曾连带 `hideStacks` 被跳过）。`MaidEmiPlugin#registerInfoRecipe` 因此单独 try/catch 且排在最后。

## 版本与资源包

- Protocol 777, data version 5023, resource pack format 97.1, datapack format 121.0.

## 客户端、输入与渲染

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

## 注册表与数据组件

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

## 实体、物品与其他 API 更名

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
