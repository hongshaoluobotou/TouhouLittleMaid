package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.ai.agent.context.GameContextRegister;
import com.github.tartaricacid.touhoulittlemaid.ai.agent.skill.SkillLoader;
import com.github.tartaricacid.touhoulittlemaid.ai.agent.tool.ToolRegister;
import com.github.tartaricacid.touhoulittlemaid.ai.service.SerializerRegister;
import com.github.tartaricacid.touhoulittlemaid.block.multiblock.MultiBlockManager;
import com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.TaczCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.ysm.YsmCompat;
import com.github.tartaricacid.touhoulittlemaid.debug.target.DebugMaidManager;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.ExtraMaidBrainManager;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.edible.MaidEdibleBlockManager;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.fishing.FishingTypeManager;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.BackpackManager;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleRegister;
import com.github.tartaricacid.touhoulittlemaid.entity.info.ServerCustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.entity.item.control.BroomControlManager;
import com.github.tartaricacid.touhoulittlemaid.entity.task.TaskManager;
import com.github.tartaricacid.touhoulittlemaid.entity.task.crop.SpecialCropManager;
import com.github.tartaricacid.touhoulittlemaid.entity.task.meal.MaidMealManager;
import com.github.tartaricacid.touhoulittlemaid.item.bauble.BaubleManager;
import com.github.tartaricacid.touhoulittlemaid.util.AnnotatedInstanceUtil;

/**
 * 公共注册入口。两端的入口点都必须在注册阶段调用 {@link #bootstrap()}，
 * 并在游戏启动（两个加载器各自的“公共初始化”时机）调用 {@link #commonSetup()}。
 *
 * <p>通过 {@link Class#forName(String, boolean, ClassLoader)} 触发各 {@code Init*} 类的静态初始化，
 * 从而执行其中的注册调用。
 */
public final class CommonInit {
    private static boolean initialized = false;
    private static boolean setup = false;

    private CommonInit() {
    }

    public static synchronized void bootstrap() {
        if (initialized) {
            return;
        }
        initialized = true;

        load(InitSounds.class);
        load(InitBlocks.class);
        load(InitItems.class);
        load(InitCreativeTabs.class);
        load(InitRecipes.class);
        load(InitTrigger.class);
        load(InitLootModifier.class);
        load(InitPoi.class);
        load(InitEntities.class);
        load(InitAttribute.class);
        load(InitDataComponent.class);
        load(InitDataAttachment.class);
        load(InitBrains.class);
        // 菜单类型需在注册表冻结前创建（Fabric 在静态初始化时立即注册）
        InitMenus.bootstrap();
    }

    /**
     * 加载器无关的初始化逻辑：扩展发现、各类管理器注册。
     */
    public static synchronized void commonSetup() {
        if (setup) {
            return;
        }
        setup = true;

        YsmCompat.init();
        TaczCompat.init();
        ServerCustomPackLoader.reloadPacks();

        TouhouLittleMaid.EXTENSIONS = AnnotatedInstanceUtil.getModExtensions();
        ExtraMaidBrainManager.init();
        TaskManager.init();
        BackpackManager.init();
        BaubleManager.init();
        MultiBlockManager.init();
        MaidMealManager.init();
        FishingTypeManager.init();
        SerializerRegister.init();
        // FunctionCallRegister.init();
        SkillLoader.init();
        GameContextRegister.init();
        ToolRegister.init();
        ChatBubbleRegister.init();
        DebugMaidManager.init();
        BroomControlManager.init();
        SpecialCropManager.init();
        MaidEdibleBlockManager.init();
        registerEventListeners();
    }

    /**
     * 注册公共侧的事件监听
     */
    private static void registerEventListeners() {
        com.github.tartaricacid.touhoulittlemaid.platform.IPlatformHelper platform =
                com.github.tartaricacid.touhoulittlemaid.platform.Platform.get();
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.MaidDamageEvent.class,
                com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.RandomEmoji::addHurtChatText);

        // 女仆交互事件：注册顺序即执行顺序（等价于 NeoForge 的事件优先级）
        // 调试棒优先级最高，命中后直接取消后续交互
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.DebugStickClickEvent::onInteract);
        // LOW：先处理下坐骑，避免潜行右击时同时触发其他交互
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.DismountMaidEvent::onInteract);
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.UseFavorabilityToolEvent::onInteract);
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.GetExpBottleEvent::onInteract);
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.ApplyPotionEffectEvent::onInteractMaid);
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.ApplyGoldenAppleEvent::onInteractMaid);
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.SaddleMaidEvent::onInteract);
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.HandleBackpackEvent::onInteractMaid);
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.MaidAreaClickEvent::onInteract);
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.SlabClickEvent::onInteract);
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.UseNameTagEvent::onInteractServer);
        // LOWEST：最后处理潜行切换坐姿
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.SwitchSittingEvent::onInteractMaid);

        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.MaidDeathEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.MaidDeathFavorability::onDeath);
        platform.registerEvent(com.github.tartaricacid.touhoulittlemaid.api.event.MaidFavorabilityLevelChangeEvent.class,
                com.github.tartaricacid.touhoulittlemaid.event.maid.MaidDropBaubleEvent::onFavorabilityLevelChange);
    }

    private static void load(Class<?> clazz) {
        try {
            Class.forName(clazz.getName(), true, clazz.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Failed to initialize " + clazz.getName(), e);
        }
    }
}
