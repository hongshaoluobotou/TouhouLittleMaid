package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.network.message.CarryOnTutorialPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.BeaconAbsorbPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.CChessToClientPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.CChessToServerPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.ChairModelPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.CheckSchedulePosPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.CuriosS2CUpdatePacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.DismountPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.FoxScrollPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.GomokuClientPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.GomokuServerPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidChatBubblePacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ItemBreakPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidAnimationPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidConfigPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidModelPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidSubConfigPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidTaskPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.OpenBeaconGuiPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.OpenChairGuiPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.OpenMaidGuiPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.OpenPlayerInventoryPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.OpenSwitcherGuiPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.PlayMaidSoundAtPosPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.PlayMaidSoundPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.RefreshMaidBrainPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.RequestEffectPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SaveSwitcherDataPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SendEffectPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SendNameTagPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.ServantBellSetPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SetAttackListPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SetBeaconOverflowPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SetBeaconPotionPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SetMaidSoundIdPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SetScrollPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SpawnParticlePackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.StorageAndTakePowerPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncBaublePackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncDataPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncMaidAreaPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.TeleportItemParticlePackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.ToggleTabPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.WChessToClientPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.WChessToServerPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.WirelessIOFilterSlotPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.WirelessIOGuiPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.WirelessIOSlotConfigPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.ClearMaidAIDataPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.OpenAIConfigPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.OpenMaidAIChatPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.SaveLLMSitePacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.SaveMaidAIDataPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.SaveTTSSitePacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.SendUserChatPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncYsmMaidDataPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.YsmMaidModelPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.SyncAISitesPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.SyncMaidAIDataPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.TTSAudioToClientPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.TTSSystemAudioToClientPackage;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

/**
 * Fabric 端的网络载荷注册（方向与 NeoForge 端保持一致）。
 */
public final class FabricNetworkRegistration {
    private FabricNetworkRegistration() {
    }

    /**
     * 注册所有自定义载荷。必须在客户端与服务端都执行。
     */
    public static void registerPayloads() {
        PayloadTypeRegistry.serverboundPlay().register(MaidModelPackage.TYPE, MaidModelPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ChairModelPackage.TYPE, ChairModelPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenChairGuiPackage.TYPE, OpenChairGuiPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(MaidConfigPackage.TYPE, MaidConfigPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(MaidTaskPackage.TYPE, MaidTaskPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SendNameTagPackage.TYPE, SendNameTagPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CarryOnTutorialPacket.TYPE, CarryOnTutorialPacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CarryOnTutorialPacket.TYPE, CarryOnTutorialPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MaidChatBubblePacket.TYPE, MaidChatBubblePacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ItemBreakPackage.TYPE, ItemBreakPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SpawnParticlePackage.TYPE, SpawnParticlePackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncDataPackage.TYPE, SyncDataPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(WirelessIOGuiPackage.TYPE, WirelessIOGuiPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(WirelessIOFilterSlotPackage.TYPE, WirelessIOFilterSlotPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(WirelessIOSlotConfigPackage.TYPE, WirelessIOSlotConfigPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenBeaconGuiPackage.TYPE, OpenBeaconGuiPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SetBeaconPotionPackage.TYPE, SetBeaconPotionPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(StorageAndTakePowerPackage.TYPE, StorageAndTakePowerPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SetBeaconOverflowPackage.TYPE, SetBeaconOverflowPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(BeaconAbsorbPackage.TYPE, BeaconAbsorbPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenSwitcherGuiPackage.TYPE, OpenSwitcherGuiPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SaveSwitcherDataPackage.TYPE, SaveSwitcherDataPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ToggleTabPackage.TYPE, ToggleTabPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestEffectPackage.TYPE, RequestEffectPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SendEffectPackage.TYPE, SendEffectPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayMaidSoundPackage.TYPE, PlayMaidSoundPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PlayMaidSoundAtPosPackage.TYPE, PlayMaidSoundAtPosPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SetMaidSoundIdPackage.TYPE, SetMaidSoundIdPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(GomokuClientPackage.TYPE, GomokuClientPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(GomokuServerPackage.TYPE, GomokuServerPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(FoxScrollPackage.TYPE, FoxScrollPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SetScrollPackage.TYPE, SetScrollPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CheckSchedulePosPacket.TYPE, CheckSchedulePosPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncMaidAreaPackage.TYPE, SyncMaidAreaPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ServantBellSetPackage.TYPE, ServantBellSetPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SetAttackListPackage.TYPE, SetAttackListPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RefreshMaidBrainPackage.TYPE, RefreshMaidBrainPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(MaidSubConfigPackage.TYPE, MaidSubConfigPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CChessToClientPackage.TYPE, CChessToClientPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CChessToServerPackage.TYPE, CChessToServerPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(WChessToClientPackage.TYPE, WChessToClientPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(WChessToServerPackage.TYPE, WChessToServerPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SendUserChatPackage.TYPE, SendUserChatPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TTSAudioToClientPackage.TYPE, TTSAudioToClientPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SaveMaidAIDataPackage.TYPE, SaveMaidAIDataPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TTSSystemAudioToClientPackage.TYPE, TTSSystemAudioToClientPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ClearMaidAIDataPacket.TYPE, ClearMaidAIDataPacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenMaidGuiPackage.TYPE, OpenMaidGuiPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OpenPlayerInventoryPackage.TYPE, OpenPlayerInventoryPackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(DismountPackage.TYPE, DismountPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MaidAnimationPackage.TYPE, MaidAnimationPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncBaublePackage.TYPE, SyncBaublePackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CuriosS2CUpdatePacket.TYPE, CuriosS2CUpdatePacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TeleportItemParticlePackage.TYPE, TeleportItemParticlePackage.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenMaidAIChatPacket.TYPE, OpenMaidAIChatPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncMaidAIDataPacket.TYPE, SyncMaidAIDataPacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(OpenAIConfigPacket.TYPE, OpenAIConfigPacket.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncAISitesPacket.TYPE, SyncAISitesPacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SaveLLMSitePacket.TYPE, SaveLLMSitePacket.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SaveTTSSitePacket.TYPE, SaveTTSSitePacket.STREAM_CODEC);

        PayloadTypeRegistry.serverboundPlay().register(YsmMaidModelPackage.TYPE, YsmMaidModelPackage.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncYsmMaidDataPackage.TYPE, SyncYsmMaidDataPackage.STREAM_CODEC);
    }
}
