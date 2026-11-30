package com.github.tartaricacid.touhoulittlemaid.compat.jade.provider;

import com.github.tartaricacid.touhoulittlemaid.api.task.IMaidTask;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.schedule.Activity;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

// 实体组件：驯服女仆的额外信息（当前任务 / 日程 / 好感度等）。
// 此类只持有"与 Jade 无关"的纯 tooltip 拼装逻辑，双端通用；但拼装过程中需要给第三方附属 mod
// 一个追加信息的扩展点（AddJadeInfoEvent 等价物），而该扩展点在 NeoForge 端是 NeoForge Event 基类、
// 在 Fabric 端是项目自有的轻量事件——两端基类型不同，无法在 common 共享，因此做成抽象类，
// 由各加载器的 MaidProvider 枚举子类覆写 postAddInfoEvent 完成"投递各自平台的事件"。
// 之所以命名为 Abstract* 而非 MaidProvider：两个加载器各自有同名 MaidProvider 枚举，
// 与抽象基类同名会冲突，故抽象基类用此名。
public abstract class AbstractMaidProvider implements IEntityComponentProvider {

    protected static final Identifier UID = IdentifierUtil.modLoc("maid");

    @Override
    public void appendTooltip(ITooltip iTooltip, EntityAccessor entityAccessor, IPluginConfig iPluginConfig) {
        if (entityAccessor.getEntity() instanceof EntityMaid maid) {
            if (maid.isTame()) {
                IMaidTask task = maid.getTask();
                iTooltip.add(Component.translatable("top.touhou_little_maid.entity_maid.task").append(task.getName()));

                // 添加于 Mode 之下，用于给 Mode 添加额外的信息。
                // 该扩展点双端语义一致，但事件基类型不同（见 postAddInfoEvent 各端实现）。
                postAddInfoEvent(maid, iTooltip, iPluginConfig);

                iTooltip.add(Component.translatable("top.touhou_little_maid.entity_maid.schedule").append(getActivityTransText(maid)));
                iTooltip.add(Component.translatable("top.touhou_little_maid.entity_maid.favorability", maid.getFavorabilityManager().getLevel()));
                iTooltip.add(Component.translatable("top.touhou_little_maid.entity_maid.nex_favorability_point", maid.getFavorabilityManager().nextLevelPoint()));
                if (maid.getSyncInvulnerable()) {
                    iTooltip.add(Component.translatable("top.touhou_little_maid.entity_maid.invulnerable").withStyle(ChatFormatting.DARK_PURPLE));
                }
            }
        }
    }

    /**
     * 投递"追加女仆信息"扩展事件。双端各自实现：
     * NeoForge 端投递 {@code neoforge...api.event.AddJadeInfoEvent}（继承 NeoForge Event，走 EVENT_BUS）；
     * Fabric 端投递等价的轻量事件（不引入 NeoForge 依赖），由 FabricEventDispatcher 派发。
     * 默认空实现，防止 common 被错误实例化时静默无扩展点。
     */
    protected void postAddInfoEvent(EntityMaid maid, ITooltip iTooltip, IPluginConfig iPluginConfig) {
    }

    @Override
    public Identifier getUid() {
        return UID;
    }

    private MutableComponent getActivityTransText(EntityMaid maid) {
        return getActivityTransText(maid.getScheduleDetail());
    }

    private MutableComponent getActivityTransText(Activity activity) {
        return Component.translatable("gui.touhou_little_maid.activity." + activity.getName());
    }
}
