package com.github.tartaricacid.touhoulittlemaid.item.bauble;

import com.github.tartaricacid.touhoulittlemaid.advancements.maid.TriggerType;
import com.github.tartaricacid.touhoulittlemaid.api.bauble.IMaidBauble;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidWirelessIOEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitTrigger;
import com.github.tartaricacid.touhoulittlemaid.inventory.handler.WirelessIOItemHandler;
import com.github.tartaricacid.touhoulittlemaid.item.ItemWirelessIO;
import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.network.message.TeleportItemParticlePackage;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WirelessIOBauble implements IMaidBauble {
    private static final int SLOT_NUM = 38;

    @Override
    public void onTick(EntityMaid maid, ItemStack baubleItem) {
        // 女仆 GUI 打开时不进行物品传输，避免潜在的刷物品问题
        if (maid.level.isClientSide() || maid.tickCount % 100 != 0 || maid.guiOpening) {
            return;
        }

        // 是否已经标记了坐标
        BlockPos pos = ItemWirelessIO.getBindingPos(baubleItem);
        if (pos == null) {
            return;
        }

        // 是否在工作范围内
        Vec3 centerOf = Vec3.atCenterOf(pos);
        float maxDistance = maid.getHomeRadius();
        if (maid.distanceToSqr(centerOf) > (maxDistance * maxDistance)) {
            return;
        }
        BlockEntity te = maid.level.getBlockEntity(pos);
        if (te == null) {
            return;
        }

        // 依据输入输出，选择不同的朝向
        boolean isMaidToChest = ItemWirelessIO.isMaidToChest(baubleItem);
        Direction side = isMaidToChest ? Direction.UP : Direction.DOWN;

        // 获取容器的 Capabilities
        var chestInv = Platform.get().getItemCapabilityHelper().getBlockContainer(te, side);
        if (chestInv == null) {
            return;
        }

        var maidInv = maid.getAvailableInv(false);
        var filterList = new WirelessIOItemHandler();
        ItemsUtil.loadContainerFromComponent(filterList, baubleItem);
        var slotConfig = getSlotConfig(baubleItem, maidInv);
        boolean isBlacklist = ItemWirelessIO.isBlacklist(baubleItem);

        if (isMaidToChest) {
            var event = new MaidWirelessIOEvent.MaidToChest(
                    maid, maidInv, chestInv, filterList, isBlacklist, slotConfig
            );
            if (!Platform.get().postEvent(event).isCanceled()) {
                maidToChest(maid, pos, isBlacklist, maidInv, chestInv, filterList, slotConfig);
            }
        } else {
            var event = new MaidWirelessIOEvent.ChestToMaid(
                    maid, maidInv, chestInv, filterList, isBlacklist, slotConfig
            );
            if (!Platform.get().postEvent(event).isCanceled()) {
                chestToMaid(maid, pos, isBlacklist, chestInv, maidInv, filterList, slotConfig);
            }
        }

        if (maid.getOwner() instanceof ServerPlayer serverPlayer) {
            InitTrigger.MAID_EVENT.get().trigger(serverPlayer, TriggerType.USE_WIRELESS_IO);
        }
    }

    private static ItemStack insertItemStacked(Container inventory, ItemStack stack, boolean simulate,
                                               @Nullable List<Boolean> slotConfig) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        // 不可堆叠的物品，不用考虑背包碎片化问题，直接遍历插入
        if (!stack.isStackable()) {
            return insertItem(inventory, stack, simulate, slotConfig);
        }

        int size = inventory.getContainerSize();

        // 第一次遍历，优先补满已有堆叠，避免背包碎片化
        for (int i = 0; i < size; i++) {
            // 如果该槽位配置被禁用，那么不插入物品
            if (slotConfig != null && i < slotConfig.size() && slotConfig.get(i)) {
                continue;
            }
            ItemStack slotStack = inventory.getItem(i);
            if (!slotStack.isEmpty() && slotStack.isStackable() && ItemStack.isSameItemSameComponents(slotStack, stack)) {
                stack = ItemsUtil.insertItem(inventory, i, stack, simulate);
                if (stack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
        }

        // 第二次遍历，这次仅填充空槽
        for (int i = 0; i < size; i++) {
            if (slotConfig != null && i < slotConfig.size() && slotConfig.get(i)) {
                continue;
            }
            ItemStack slotStack = inventory.getItem(i);
            if (slotStack.isEmpty()) {
                stack = ItemsUtil.insertItem(inventory, i, stack, simulate);
                if (stack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
        }

        return stack;
    }

    private static ItemStack insertItem(Container dest, ItemStack stack, boolean simulate,
                                        @Nullable List<Boolean> slotConfig) {
        if (stack.isEmpty()) {
            return stack;
        }
        for (int i = 0; i < dest.getContainerSize(); i++) {
            // 如果该槽位配置被禁用，那么不插入物品
            if (slotConfig != null && i < slotConfig.size() && slotConfig.get(i)) {
                continue;
            }
            // 逐次插入物品，直至为空
            stack = ItemsUtil.insertItem(dest, i, stack, simulate);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }
        return stack;
    }

    private static List<Boolean> getSlotConfig(ItemStack baubleItem, Container maidInv) {
        List<Boolean> slotConfig = ItemWirelessIO.getSlotConfig(baubleItem);
        List<Boolean> slotConfigData = new ArrayList<>(Collections.nCopies(SLOT_NUM, false));
        if (slotConfig != null) {
            for (int i = 0; i < Math.min(SLOT_NUM, slotConfig.size()); i++) {
                slotConfigData.set(i, Boolean.TRUE.equals(slotConfig.get(i)));
            }
            // 主副手槽位的设置，因为背包是可变大小的，需要动态复制主副手的 index
            boolean mainHand = slotConfigData.get(SLOT_NUM - 2);
            boolean offHand = slotConfigData.get(SLOT_NUM - 1);
            slotConfigData.set(maidInv.getContainerSize() - 2, mainHand);
            slotConfigData.set(maidInv.getContainerSize() - 1, offHand);
        }
        return slotConfigData;
    }

    private static boolean allowMove(ItemStack stack, boolean isBlacklist, Container filterList) {
        if (stack.isEmpty()) {
            return false;
        }
        for (int i = 0; i < filterList.getContainerSize(); i++) {
            ItemStack filterStack = filterList.getItem(i);
            if (ItemStack.isSameItem(stack, filterStack)) {
                return !isBlacklist;
            }
        }
        return isBlacklist;
    }

    private static void maidToChest(
            EntityMaid maid, BlockPos chestPos, boolean isBlacklist,
            Container maidInv, Container chestInv,
            Container filterList, List<Boolean> slotConfig
    ) {
        int delayTicks = 0;
        for (int i = 0; i < maidInv.getContainerSize(); i++) {
            // 槽位配置检查
            if (i < slotConfig.size() && slotConfig.get(i)) {
                continue;
            }

            // 黑白名单检查
            ItemStack maidInvItem = maidInv.getItem(i).copy();
            boolean allowMove = allowMove(maidInvItem, isBlacklist, filterList);
            if (!allowMove) {
                continue;
            }

            int beforeCount = maidInvItem.getCount();
            ItemStack simulated = ItemsUtil.insertItemStacked(chestInv, maidInvItem, true, null);
            ItemStack extracted = ItemsUtil.extractItem(maidInv, i, beforeCount - simulated.getCount(), false, null);
            ItemStack after = ItemsUtil.insertItemStacked(chestInv, extracted, false, null);
            int moved = extracted.getCount() - after.getCount();
            if (!after.isEmpty()) {
                ItemStack remaining = ItemsUtil.insertItem(maidInv, i, after, false);
                if (!remaining.isEmpty() && maid.level instanceof ServerLevel level) {
                    maid.spawnAtLocation(level, remaining);
                }
            }

            if (moved > 0) {
                // 发射粒子和音效
                NetworkHandler.sendToNearby(maid, new TeleportItemParticlePackage(
                        maid.getId(), chestPos, maidInvItem.copyWithCount(moved), false, delayTicks
                ));
                delayTicks++;
            }
        }
    }

    private static void chestToMaid(
            EntityMaid maid, BlockPos chestPos, boolean isBlacklist,
            Container chestInv, Container maidInv,
            Container filterList, List<Boolean> slotConfig
    ) {
        int delayTicks = 0;
        for (int i = 0; i < chestInv.getContainerSize(); i++) {
            // 女仆的槽位配置检查在后面的 insertItemStacked 里
            ItemStack chestInvItem = ItemsUtil.extractItem(chestInv, i, Integer.MAX_VALUE, true, null);
            boolean allowMove = allowMove(chestInvItem, isBlacklist, filterList);
            if (!allowMove) {
                continue;
            }

            int beforeCount = chestInvItem.getCount();
            // 先按槽位限制模拟接收量，再实际提取，不能先给女仆复制物品再尝试扣箱子。
            ItemStack simulated = insertItemStacked(maidInv, chestInvItem, true, slotConfig);
            int amount = beforeCount - simulated.getCount();
            ItemStack extracted = ItemsUtil.extractItem(chestInv, i, amount, false, null);
            if (!extracted.isEmpty()) {
                ItemStack after = insertItemStacked(maidInv, extracted.copy(), false, slotConfig);
                if (!after.isEmpty()) {
                    ItemStack remaining = ItemsUtil.insertItem(chestInv, i, after, false);
                    if (!remaining.isEmpty()) {
                        remaining = ItemsUtil.insertItemStacked(chestInv, remaining, false, null);
                    }
                    if (!remaining.isEmpty() && maid.level instanceof ServerLevel level) {
                        maid.spawnAtLocation(level, remaining);
                    }
                }
                int moved = extracted.getCount() - after.getCount();
                if (moved <= 0) {
                    continue;
                }
                // 发射粒子和音效
                NetworkHandler.sendToNearby(maid, new TeleportItemParticlePackage(
                        maid.getId(), chestPos, extracted.copyWithCount(moved), true, delayTicks
                ));
                delayTicks++;
            }
        }
    }
}
