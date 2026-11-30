package com.github.tartaricacid.touhoulittlemaid.client.util;

import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityBroom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 扫把乘客包的「待补挂」队列。
 *
 * <p>乘客包（{@code ClientboundSetPassengersPacket}）可能先于乘客实体的生成包到达客户端，
 * 此时原版/旧实现会把尚未生成的乘客静默丢弃，造成客户端与服务端的乘客状态 desync
 * （典型场景：改名重进后新玩家实体 + {@code ServerPlayer#loadAndSpawnParentVehicle} 递归重建
 * 扫把与女仆，两者生成时序错位）。这里把"包内声明但实体未生成"的乘客登记入队，
 * 待实体加入世界后（或客户端 tick 兜底）补挂。
 *
 * <p>逻辑放在普通类而非 mixin 内：mixin 的辅助方法要求 private，无法被加载器的 tick 钩子调用。
 */
public final class PendingPassengerQueue {
    /**
     * 车辆实体 ID -> 已在包中声明、但当时客户端尚未生成的乘客实体 ID 集合。
     */
    private static final Map<Integer, Set<Integer>> PENDING = new HashMap<>();

    private PendingPassengerQueue() {
    }

    /**
     * 乘客包代表车辆乘客的最新权威状态，处理前先清空该车辆的全部待补挂记录。
     */
    public static void clearVehicle(int vehicleId) {
        PENDING.remove(vehicleId);
    }

    /**
     * 登记一个因实体尚未生成而无法立即挂载的乘客。
     */
    public static void enqueue(int vehicleId, int passengerId) {
        PENDING.computeIfAbsent(vehicleId, k -> new HashSet<>()).add(passengerId);
    }

    /**
     * 某实体加入世界后，若它在待补挂队列中则立即补挂（handleAddEntity 注入的即时路径）。
     */
    public static void onEntityAdded(int entityId) {
        Integer vehicleId = null;
        for (Map.Entry<Integer, Set<Integer>> entry : PENDING.entrySet()) {
            if (entry.getValue().contains(entityId)) {
                vehicleId = entry.getKey();
                break;
            }
        }
        if (vehicleId == null) {
            return;
        }
        Set<Integer> pending = PENDING.get(vehicleId);
        pending.remove(entityId);
        if (pending.isEmpty()) {
            PENDING.remove(vehicleId);
        }
        tryMount(entityId, vehicleId);
    }

    /**
     * 客户端 tick 兜底：把已生成、但此前因实体未生成而被延后的乘客补挂。
     * 由两端加载器的客户端 tick 钩子每 tick 调用。
     */
    public static void processPending() {
        if (PENDING.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        for (var it = PENDING.entrySet().iterator(); it.hasNext(); ) {
            var entry = it.next();
            Entity vehicle = level.getEntity(entry.getKey());
            if (!(vehicle instanceof EntityBroom)) {
                it.remove();
                continue;
            }
            for (var pit = entry.getValue().iterator(); pit.hasNext(); ) {
                int passengerId = pit.next();
                Entity passenger = level.getEntity(passengerId);
                // 仅当该乘客当前不在任何载具上时才挂，避免拽回已主动下车的实体
                if (passenger != null && passenger.getVehicle() == null) {
                    passenger.startRiding(vehicle, true, true);
                    pit.remove();
                }
            }
            if (entry.getValue().isEmpty()) {
                it.remove();
            }
        }
    }

    private static void tryMount(int passengerId, int vehicleId) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        Entity passenger = level.getEntity(passengerId);
        if (passenger == null || passenger.getVehicle() != null) {
            return;
        }
        Entity vehicle = level.getEntity(vehicleId);
        if (vehicle instanceof EntityBroom) {
            passenger.startRiding(vehicle, true, true);
        }
    }
}
