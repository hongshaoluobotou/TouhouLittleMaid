package com.github.tartaricacid.touhoulittlemaid.network.message;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;

import com.github.tartaricacid.touhoulittlemaid.data.MaidNumAttachment;
import com.github.tartaricacid.touhoulittlemaid.data.PowerAttachment;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment;
import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityMaidBeacon;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.github.tartaricacid.touhoulittlemaid.platform.network.IPacketContext;

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

public record StorageAndTakePowerPackage(BlockPos pos, float powerNum,
                                         boolean isStorage) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<StorageAndTakePowerPackage> TYPE = new CustomPacketPayload.Type<>(modLoc("save_and_take_power"));
    public static final StreamCodec<ByteBuf, StorageAndTakePowerPackage> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC,
            StorageAndTakePowerPackage::pos,
            ByteBufCodecs.FLOAT,
            StorageAndTakePowerPackage::powerNum,
            ByteBufCodecs.BOOL,
            StorageAndTakePowerPackage::isStorage,
            StorageAndTakePowerPackage::new
    );

    public static void handle(StorageAndTakePowerPackage message, IPacketContext context) {
        // 客户端传入的负数会把取出变成反向充值；NaN 也不能进入持久化数值。
        if (!Float.isFinite(message.powerNum) || message.powerNum <= 0) {
            return;
        }
        if (!context.isClientbound()) {
            context.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) context.player();
                Level world = sender.level();
                if (sender.isWithinBlockInteractionRange(message.pos, 0) && world.isLoaded(message.pos)) {
                    BlockEntity te = world.getBlockEntity(message.pos);
                    if (te instanceof BlockEntityMaidBeacon beacon) {
                        PowerAttachment power = Platform.get().getAttachmentHelper().getData(sender, InitDataAttachment.POWER_NUM);
                        MaidNumAttachment maidNum = Platform.get().getAttachmentHelper().getData(sender, InitDataAttachment.MAID_NUM);
                        if (message.isStorage) {
                            storageLogic(message.powerNum, power, beacon);
                        } else {
                            takeLogic(message.powerNum, power, beacon);
                        }

                        com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler.sendToClientPlayer(new SyncDataPackage(power.get(), maidNum.get()), sender);
                    }
                }
            });
        }
    }

    private static void storageLogic(float powerNum, PowerAttachment playerPower, BlockEntityMaidBeacon beacon) {
        boolean playerPowerIsEnough = powerNum <= playerPower.get();
        boolean beaconNotFull = powerNum + beacon.getStoragePower() <= beacon.getMaxStorage();
        if (playerPowerIsEnough) {
            if (beaconNotFull) {
                playerPower.min(powerNum);
                beacon.setStoragePower(beacon.getStoragePower() + powerNum);
            } else {
                playerPower.min(beacon.getMaxStorage() - beacon.getStoragePower());
                beacon.setStoragePower(beacon.getMaxStorage());
            }
        }
    }

    private static void takeLogic(float powerNum, PowerAttachment playerPower, BlockEntityMaidBeacon beacon) {
        boolean beaconIsEnough = powerNum <= beacon.getStoragePower();
        boolean playerNotFull = powerNum + playerPower.get() < PowerAttachment.MAX_POWER;
        if (beaconIsEnough) {
            if (playerNotFull) {
                beacon.setStoragePower(beacon.getStoragePower() - powerNum);
                playerPower.add(powerNum);
            } else {
                beacon.setStoragePower(beacon.getStoragePower() - PowerAttachment.MAX_POWER + playerPower.get());
                playerPower.set(PowerAttachment.MAX_POWER);
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
