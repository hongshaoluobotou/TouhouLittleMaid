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
import com.github.tartaricacid.touhoulittlemaid.platform.fabric.FabricPacketContext;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/**
 * Fabric 服务端的客户端→服务端载荷接收器。
 */
public final class FabricServerNetworkHandlers {
    private FabricServerNetworkHandlers() {
    }

    /**
     * 注册服务端接收器
     */
    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(CarryOnTutorialPacket.TYPE, (payload, context) -> CarryOnTutorialPacket.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(MaidModelPackage.TYPE, (payload, context) -> MaidModelPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(ChairModelPackage.TYPE, (payload, context) -> ChairModelPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(MaidConfigPackage.TYPE, (payload, context) -> MaidConfigPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(MaidTaskPackage.TYPE, (payload, context) -> MaidTaskPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SendNameTagPackage.TYPE, (payload, context) -> SendNameTagPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(WirelessIOGuiPackage.TYPE, (payload, context) -> WirelessIOGuiPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(WirelessIOFilterSlotPackage.TYPE, (payload, context) -> WirelessIOFilterSlotPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(WirelessIOSlotConfigPackage.TYPE, (payload, context) -> WirelessIOSlotConfigPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SetBeaconPotionPackage.TYPE, (payload, context) -> SetBeaconPotionPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(StorageAndTakePowerPackage.TYPE, (payload, context) -> StorageAndTakePowerPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SetBeaconOverflowPackage.TYPE, (payload, context) -> SetBeaconOverflowPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SaveSwitcherDataPackage.TYPE, (payload, context) -> SaveSwitcherDataPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(ToggleTabPackage.TYPE, (payload, context) -> ToggleTabPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(RequestEffectPackage.TYPE, (payload, context) -> RequestEffectPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SetMaidSoundIdPackage.TYPE, (payload, context) -> SetMaidSoundIdPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(GomokuServerPackage.TYPE, (payload, context) -> GomokuServerPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SetScrollPackage.TYPE, (payload, context) -> SetScrollPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(ServantBellSetPackage.TYPE, (payload, context) -> ServantBellSetPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SetAttackListPackage.TYPE, (payload, context) -> SetAttackListPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(RefreshMaidBrainPackage.TYPE, (payload, context) -> RefreshMaidBrainPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(MaidSubConfigPackage.TYPE, (payload, context) -> MaidSubConfigPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(CChessToServerPackage.TYPE, (payload, context) -> CChessToServerPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(WChessToServerPackage.TYPE, (payload, context) -> WChessToServerPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SendUserChatPackage.TYPE, (payload, context) -> SendUserChatPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SaveMaidAIDataPackage.TYPE, (payload, context) -> SaveMaidAIDataPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(ClearMaidAIDataPacket.TYPE, (payload, context) -> ClearMaidAIDataPacket.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(OpenMaidGuiPackage.TYPE, (payload, context) -> OpenMaidGuiPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(DismountPackage.TYPE, (payload, context) -> DismountPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(OpenMaidAIChatPacket.TYPE, (payload, context) -> OpenMaidAIChatPacket.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(OpenAIConfigPacket.TYPE, (payload, context) -> OpenAIConfigPacket.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SaveLLMSitePacket.TYPE, (payload, context) -> SaveLLMSitePacket.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(SaveTTSSitePacket.TYPE, (payload, context) -> SaveTTSSitePacket.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
        ServerPlayNetworking.registerGlobalReceiver(YsmMaidModelPackage.TYPE, (payload, context) -> YsmMaidModelPackage.handle(payload,
                new FabricPacketContext(false, context.player(), context.server())));
    }
}
