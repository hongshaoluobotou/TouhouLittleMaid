package com.github.tartaricacid.touhoulittlemaid.compat.top;

import com.github.tartaricacid.touhoulittlemaid.api.task.IMaidTask;
import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityMaidBeacon;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.item.ItemMaidBeacon;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import mcjty.theoneprobe.api.ElementAlignment;
import mcjty.theoneprobe.api.IBlockDisplayOverride;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeHitEntityData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoEntityProvider;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.ProbeMode;
import mcjty.theoneprobe.apiimpl.providers.DefaultProbeInfoProvider;
import mcjty.theoneprobe.config.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * TheOneProbe 兼容的共享实现（双端通用）。
 *
 * <p>26.3 的 TOP 同时提供 NeoForge（IMC {@code getTheOneProbe}）与 Fabric（{@code theoneprobe}
 * entrypoint，{@code TheOneProbePlugin}）两种注册方式，但 provider 的 API 完全一致，
 * 因此这里只保留一份共享实现，由各加载器薄包装接线。
 *
 * <p>原分支在「任务」一行之后会投递 {@code AddTopInfoEvent} 扩展点；26.3 已移除 KubeJS 兼容，
 * 该事件无任何消费者，故未恢复（避免凭空引入无主事件类）。
 */
public final class TopProviders {
    private TopProviders() {
    }

    public static void registerAll(ITheOneProbe probe) {
        probe.registerEntityProvider(new MaidProvider());
        probe.registerBlockDisplayOverride(new ShrineLampProvider());
    }

    public static final class MaidProvider implements IProbeInfoEntityProvider {
        private static final String ID = IdentifierUtil.modLoc("maid").toString();

        @Override
        public void addProbeEntityInfo(ProbeMode probeMode, IProbeInfo probeInfo, Player player,
                                       Level world, Entity entity, IProbeHitEntityData data) {
            if (!(entity instanceof EntityMaid maid)) {
                return;
            }
            if (maid.isTame()) {
                IMaidTask task = maid.getTask();
                MutableComponent taskTitle = Component.translatable("top.touhou_little_maid.entity_maid.task")
                        .append(task.getName());
                probeInfo.horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                        .text(taskTitle);

                MutableComponent scheduleTitle = Component.translatable("top.touhou_little_maid.entity_maid.schedule")
                        .append(getActivityTransText(maid));
                probeInfo.horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                        .text(scheduleTitle);

                MutableComponent favorabilityTitle = Component.translatable(
                        "top.touhou_little_maid.entity_maid.favorability",
                        maid.getFavorabilityManager().getLevel());
                probeInfo.horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                        .text(favorabilityTitle);

                MutableComponent nextFavorabilityPointTitle = Component.translatable(
                        "top.touhou_little_maid.entity_maid.nex_favorability_point",
                        maid.getFavorabilityManager().nextLevelPoint());
                probeInfo.horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                        .text(nextFavorabilityPointTitle);
            }
            if (maid.getSyncInvulnerable()) {
                MutableComponent text = Component.translatable("top.touhou_little_maid.entity_maid.invulnerable")
                        .withStyle(ChatFormatting.DARK_PURPLE);
                probeInfo.horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                        .text(text);
            }
        }

        @Override
        public String getID() {
            return ID;
        }

        private MutableComponent getActivityTransText(EntityMaid maid) {
            return getActivityTransText(maid.getScheduleDetail());
        }

        private MutableComponent getActivityTransText(Activity activity) {
            return Component.translatable("gui.touhou_little_maid.activity." + activity.getName());
        }
    }

    public static final class ShrineLampProvider implements IBlockDisplayOverride {
        @Override
        public boolean overrideStandardInfo(ProbeMode mode, IProbeInfo probeInfo, Player player,
                                            Level world, BlockState blockState, IProbeHitData data) {
            BlockEntity te = world.getBlockEntity(data.getPos());
            if (te instanceof BlockEntityMaidBeacon lamp) {
                DefaultProbeInfoProvider.showStandardBlockInfo(Config.getRealConfig(), mode, probeInfo,
                        blockState, blockState.getBlock(), world, data.getPos(), player, data);

                float storagePower = lamp.getStoragePower();
                float costPower = lamp.getEffectCost() * 900;
                probeInfo.horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                        .text(Component.translatable("tooltips.touhou_little_maid.maid_beacon.desc",
                                ItemMaidBeacon.DECIMAL_FORMAT.format(storagePower)));
                if (lamp.getPotionIndex() == -1) {
                    probeInfo.horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                            .text(Component.translatable("gui.touhou_little_maid.maid_beacon.cost_power",
                                    ItemMaidBeacon.DECIMAL_FORMAT.format(0)));
                } else {
                    probeInfo.horizontal(probeInfo.defaultLayoutStyle().alignment(ElementAlignment.ALIGN_CENTER))
                            .text(Component.translatable("gui.touhou_little_maid.maid_beacon.cost_power",
                                    ItemMaidBeacon.DECIMAL_FORMAT.format(costPower)));
                }
                return true;
            }
            return false;
        }
    }
}
