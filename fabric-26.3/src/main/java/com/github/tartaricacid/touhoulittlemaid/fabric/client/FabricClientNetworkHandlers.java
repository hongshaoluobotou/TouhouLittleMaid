package com.github.tartaricacid.touhoulittlemaid.fabric.client;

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
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.SyncAISitesPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.SyncMaidAIDataPacket;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.TTSAudioToClientPackage;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.TTSSystemAudioToClientPackage;
import com.github.tartaricacid.touhoulittlemaid.platform.fabric.FabricPacketContext;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Fabric 客户端的服务端→客户端载荷接收器。
 */
public final class FabricClientNetworkHandlers {
    private FabricClientNetworkHandlers() {
    }

    /**
     * 注册客户端接收器
     */
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(OpenChairGuiPackage.TYPE, (payload, context) -> OpenChairGuiPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(CarryOnTutorialPacket.TYPE, (payload, context) -> CarryOnTutorialPacket.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(MaidChatBubblePacket.TYPE, (payload, context) -> MaidChatBubblePacket.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(ItemBreakPackage.TYPE, (payload, context) -> ItemBreakPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(SpawnParticlePackage.TYPE, (payload, context) -> SpawnParticlePackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(SyncDataPackage.TYPE, (payload, context) -> SyncDataPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(OpenBeaconGuiPackage.TYPE, (payload, context) -> OpenBeaconGuiPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(BeaconAbsorbPackage.TYPE, (payload, context) -> BeaconAbsorbPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(OpenSwitcherGuiPackage.TYPE, (payload, context) -> OpenSwitcherGuiPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(SendEffectPackage.TYPE, (payload, context) -> SendEffectPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(PlayMaidSoundPackage.TYPE, (payload, context) -> PlayMaidSoundPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(PlayMaidSoundAtPosPackage.TYPE, (payload, context) -> PlayMaidSoundAtPosPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(GomokuClientPackage.TYPE, (payload, context) -> GomokuClientPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(FoxScrollPackage.TYPE, (payload, context) -> FoxScrollPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(CheckSchedulePosPacket.TYPE, (payload, context) -> CheckSchedulePosPacket.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(SyncMaidAreaPackage.TYPE, (payload, context) -> SyncMaidAreaPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(CChessToClientPackage.TYPE, (payload, context) -> CChessToClientPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(WChessToClientPackage.TYPE, (payload, context) -> WChessToClientPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(TTSAudioToClientPackage.TYPE, (payload, context) -> TTSAudioToClientPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(TTSSystemAudioToClientPackage.TYPE, (payload, context) -> TTSSystemAudioToClientPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(OpenPlayerInventoryPackage.TYPE, (payload, context) -> OpenPlayerInventoryPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(MaidAnimationPackage.TYPE, (payload, context) -> MaidAnimationPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(SyncBaublePackage.TYPE, (payload, context) -> SyncBaublePackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(CuriosS2CUpdatePacket.TYPE, (payload, context) -> CuriosS2CUpdatePacket.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(TeleportItemParticlePackage.TYPE, (payload, context) -> TeleportItemParticlePackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(SyncMaidAIDataPacket.TYPE, (payload, context) -> SyncMaidAIDataPacket.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(SyncAISitesPacket.TYPE, (payload, context) -> SyncAISitesPacket.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
        ClientPlayNetworking.registerGlobalReceiver(SyncYsmMaidDataPackage.TYPE, (payload, context) -> SyncYsmMaidDataPackage.handle(payload,
                new FabricPacketContext(true, context.player(), context.client())));
    }
}
