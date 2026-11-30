package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.client.input.MaidKeyMappings;
import com.github.tartaricacid.touhoulittlemaid.client.util.PendingPassengerQueue;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityBroom;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Shadow
    private ClientLevel level;

    @Inject(method = "handleSetEntityPassengersPacket",
            at = @At(value = "HEAD"),
            cancellable = true)
    private void tlmHandleSetEntityPassengersPacket(ClientboundSetPassengersPacket packet, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener listener = (ClientPacketListener) (Object) this;
        PacketUtils.ensureRunningOnSameThread(packet, listener, minecraft.packetProcessor());
        Entity vehicleEntity = this.level.getEntity(packet.getVehicle());
        LocalPlayer player = minecraft.player;
        if (!(vehicleEntity instanceof EntityBroom) || player == null) {
            return;
        }
        int vehicleId = packet.getVehicle();
        boolean playerWasPassenger = vehicleEntity.hasIndirectPassenger(player);
        // 本包代表车辆乘客的最新权威状态，先撤销该车辆的全部待补挂记录
        PendingPassengerQueue.clearVehicle(vehicleId);
        vehicleEntity.ejectPassengers();
        for (int passengerId : packet.getPassengers()) {
            Entity passengerEntity = this.level.getEntity(passengerId);
            if (passengerEntity == null) {
                // 实体尚未生成时不要丢弃：登记为待补挂，待实体加入世界后补挂
                PendingPassengerQueue.enqueue(vehicleId, passengerId);
                continue;
            }
            // 服务端是权威：包内声明的乘客一律重挂，与原版 handleSetEntityPassengersPacket 一致。
            // 必须用 force=true —— 上面 ejectPassengers() 刚通过 removePassenger 给所有乘客设了
            // boardingCooldown=60（Entity#removePassenger），而 canRide() 要求 boardingCooldown<=0，
            // 若用 force=false 会导致所有乘客永远挂不回去（乘客同步彻底断裂）。
            passengerEntity.startRiding(vehicleEntity, true, true);
            if (passengerEntity != player || playerWasPassenger) {
                continue;
            }
            Component mountMessage = Component.translatable("mount.onboard", MaidKeyMappings.DISMOUNT_KEY.getTranslatedKeyMessage());
            ScreenUtil.setOverlayMessage(mountMessage, false);
            minecraft.getNarrator().saySystemNow(mountMessage);
        }
        ci.cancel();
    }

    /**
     * 乘客实体加入世界后，补挂此前因实体未生成而被登记的待补挂乘客。
     */
    @Inject(method = "handleAddEntity",
            at = @At(value = "RETURN"))
    private void tlmHandleAddEntity(ClientboundAddEntityPacket packet, CallbackInfo ci) {
        PendingPassengerQueue.onEntityAdded(packet.getId());
    }
}
