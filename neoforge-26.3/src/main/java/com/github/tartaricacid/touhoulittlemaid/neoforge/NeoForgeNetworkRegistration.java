package com.github.tartaricacid.touhoulittlemaid.neoforge;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.network.message.*;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import com.github.tartaricacid.touhoulittlemaid.platform.neoforge.NeoForgePacketContext;

/**
 * NeoForge 端的网络载荷注册。
 */
@EventBusSubscriber(modid = TouhouLittleMaid.MOD_ID)
public final class NeoForgeNetworkRegistration {
    private static final String VERSION = "2.0.0";

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(VERSION);

        registrar.playToServer(MaidModelPackage.TYPE, MaidModelPackage.STREAM_CODEC, (payload, context) -> MaidModelPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(ChairModelPackage.TYPE, ChairModelPackage.STREAM_CODEC, (payload, context) -> ChairModelPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(OpenChairGuiPackage.TYPE, OpenChairGuiPackage.STREAM_CODEC, (payload, context) -> OpenChairGuiPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(MaidConfigPackage.TYPE, MaidConfigPackage.STREAM_CODEC, (payload, context) -> MaidConfigPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(MaidTaskPackage.TYPE, MaidTaskPackage.STREAM_CODEC, (payload, context) -> MaidTaskPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SendNameTagPackage.TYPE, SendNameTagPackage.STREAM_CODEC, (payload, context) -> SendNameTagPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playBidirectional(CarryOnTutorialPacket.TYPE, CarryOnTutorialPacket.STREAM_CODEC, (payload, context) -> CarryOnTutorialPacket.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(MaidChatBubblePacket.TYPE, MaidChatBubblePacket.STREAM_CODEC, (payload, context) -> MaidChatBubblePacket.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(ItemBreakPackage.TYPE, ItemBreakPackage.STREAM_CODEC, (payload, context) -> ItemBreakPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(SpawnParticlePackage.TYPE, SpawnParticlePackage.STREAM_CODEC, (payload, context) -> SpawnParticlePackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(SyncDataPackage.TYPE, SyncDataPackage.STREAM_CODEC, (payload, context) -> SyncDataPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(WirelessIOGuiPackage.TYPE, WirelessIOGuiPackage.STREAM_CODEC, (payload, context) -> WirelessIOGuiPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(WirelessIOFilterSlotPackage.TYPE, WirelessIOFilterSlotPackage.STREAM_CODEC, (payload, context) -> WirelessIOFilterSlotPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(WirelessIOSlotConfigPackage.TYPE, WirelessIOSlotConfigPackage.STREAM_CODEC, (payload, context) -> WirelessIOSlotConfigPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(OpenBeaconGuiPackage.TYPE, OpenBeaconGuiPackage.STREAM_CODEC, (payload, context) -> OpenBeaconGuiPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SetBeaconPotionPackage.TYPE, SetBeaconPotionPackage.STREAM_CODEC, (payload, context) -> SetBeaconPotionPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(StorageAndTakePowerPackage.TYPE, StorageAndTakePowerPackage.STREAM_CODEC, (payload, context) -> StorageAndTakePowerPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SetBeaconOverflowPackage.TYPE, SetBeaconOverflowPackage.STREAM_CODEC, (payload, context) -> SetBeaconOverflowPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(BeaconAbsorbPackage.TYPE, BeaconAbsorbPackage.STREAM_CODEC, (payload, context) -> BeaconAbsorbPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(OpenSwitcherGuiPackage.TYPE, OpenSwitcherGuiPackage.STREAM_CODEC, (payload, context) -> OpenSwitcherGuiPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SaveSwitcherDataPackage.TYPE, SaveSwitcherDataPackage.STREAM_CODEC, (payload, context) -> SaveSwitcherDataPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(ToggleTabPackage.TYPE, ToggleTabPackage.STREAM_CODEC, (payload, context) -> ToggleTabPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(RequestEffectPackage.TYPE, RequestEffectPackage.STREAM_CODEC, (payload, context) -> RequestEffectPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(SendEffectPackage.TYPE, SendEffectPackage.STREAM_CODEC, (payload, context) -> SendEffectPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(PlayMaidSoundPackage.TYPE, PlayMaidSoundPackage.STREAM_CODEC, (payload, context) -> PlayMaidSoundPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(PlayMaidSoundAtPosPackage.TYPE, PlayMaidSoundAtPosPackage.STREAM_CODEC, (payload, context) -> PlayMaidSoundAtPosPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SetMaidSoundIdPackage.TYPE, SetMaidSoundIdPackage.STREAM_CODEC, (payload, context) -> SetMaidSoundIdPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(GomokuClientPackage.TYPE, GomokuClientPackage.STREAM_CODEC, (payload, context) -> GomokuClientPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(GomokuServerPackage.TYPE, GomokuServerPackage.STREAM_CODEC, (payload, context) -> GomokuServerPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(FoxScrollPackage.TYPE, FoxScrollPackage.STREAM_CODEC, (payload, context) -> FoxScrollPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SetScrollPackage.TYPE, SetScrollPackage.STREAM_CODEC, (payload, context) -> SetScrollPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(CheckSchedulePosPacket.TYPE, CheckSchedulePosPacket.STREAM_CODEC, (payload, context) -> CheckSchedulePosPacket.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(SyncMaidAreaPackage.TYPE, SyncMaidAreaPackage.STREAM_CODEC, (payload, context) -> SyncMaidAreaPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(ServantBellSetPackage.TYPE, ServantBellSetPackage.STREAM_CODEC, (payload, context) -> ServantBellSetPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SetAttackListPackage.TYPE, SetAttackListPackage.STREAM_CODEC, (payload, context) -> SetAttackListPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(RefreshMaidBrainPackage.TYPE, RefreshMaidBrainPackage.STREAM_CODEC, (payload, context) -> RefreshMaidBrainPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(MaidSubConfigPackage.TYPE, MaidSubConfigPackage.STREAM_CODEC, (payload, context) -> MaidSubConfigPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(CChessToClientPackage.TYPE, CChessToClientPackage.STREAM_CODEC, (payload, context) -> CChessToClientPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(CChessToServerPackage.TYPE, CChessToServerPackage.STREAM_CODEC, (payload, context) -> CChessToServerPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(WChessToClientPackage.TYPE, WChessToClientPackage.STREAM_CODEC, (payload, context) -> WChessToClientPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(WChessToServerPackage.TYPE, WChessToServerPackage.STREAM_CODEC, (payload, context) -> WChessToServerPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SendUserChatPackage.TYPE, SendUserChatPackage.STREAM_CODEC, (payload, context) -> SendUserChatPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(TTSAudioToClientPackage.TYPE, TTSAudioToClientPackage.STREAM_CODEC, (payload, context) -> TTSAudioToClientPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SaveMaidAIDataPackage.TYPE, SaveMaidAIDataPackage.STREAM_CODEC, (payload, context) -> SaveMaidAIDataPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(TTSSystemAudioToClientPackage.TYPE, TTSSystemAudioToClientPackage.STREAM_CODEC, (payload, context) -> TTSSystemAudioToClientPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(ClearMaidAIDataPacket.TYPE, ClearMaidAIDataPacket.STREAM_CODEC, (payload, context) -> ClearMaidAIDataPacket.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(OpenMaidGuiPackage.TYPE, OpenMaidGuiPackage.STREAM_CODEC, (payload, context) -> OpenMaidGuiPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(OpenPlayerInventoryPackage.TYPE, OpenPlayerInventoryPackage.STREAM_CODEC, (payload, context) -> OpenPlayerInventoryPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(DismountPackage.TYPE, DismountPackage.STREAM_CODEC, (payload, context) -> DismountPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(MaidAnimationPackage.TYPE, MaidAnimationPackage.STREAM_CODEC, (payload, context) -> MaidAnimationPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(SyncBaublePackage.TYPE, SyncBaublePackage.STREAM_CODEC, (payload, context) -> SyncBaublePackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(CuriosS2CUpdatePacket.TYPE, CuriosS2CUpdatePacket.STREAM_CODEC, (payload, context) -> CuriosS2CUpdatePacket.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(TeleportItemParticlePackage.TYPE, TeleportItemParticlePackage.STREAM_CODEC, (payload, context) -> TeleportItemParticlePackage.handle(payload, new NeoForgePacketContext(context)));

        registrar.playToServer(OpenMaidAIChatPacket.TYPE, OpenMaidAIChatPacket.STREAM_CODEC, (payload, context) -> OpenMaidAIChatPacket.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(SyncMaidAIDataPacket.TYPE, SyncMaidAIDataPacket.STREAM_CODEC, (payload, context) -> SyncMaidAIDataPacket.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(OpenAIConfigPacket.TYPE, OpenAIConfigPacket.STREAM_CODEC, (payload, context) -> OpenAIConfigPacket.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(SyncAISitesPacket.TYPE, SyncAISitesPacket.STREAM_CODEC, (payload, context) -> SyncAISitesPacket.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SaveLLMSitePacket.TYPE, SaveLLMSitePacket.STREAM_CODEC, (payload, context) -> SaveLLMSitePacket.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToServer(SaveTTSSitePacket.TYPE, SaveTTSSitePacket.STREAM_CODEC, (payload, context) -> SaveTTSSitePacket.handle(payload, new NeoForgePacketContext(context)));

        registrar.playToServer(YsmMaidModelPackage.TYPE, YsmMaidModelPackage.STREAM_CODEC, (payload, context) -> YsmMaidModelPackage.handle(payload, new NeoForgePacketContext(context)));
        registrar.playToClient(SyncYsmMaidDataPackage.TYPE, SyncYsmMaidDataPackage.STREAM_CODEC, (payload, context) -> SyncYsmMaidDataPackage.handle(payload, new NeoForgePacketContext(context)));
    }
}
