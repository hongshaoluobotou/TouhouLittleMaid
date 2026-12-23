package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandleProxies;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/** 在 TaCZ 查询无方向物品栏时，提供包含女仆背包的 InvWrapper。 */
public final class TaczAmmoInventory {
    // TaCZ 的 handlers[0] 和 [1] 分别用于手持物品和护甲，取弹时传入空方向，读取 [2]。
    private static final int UNSIDED = 2;
    private static final TaczAmmoInventory INSTANCE = load();

    private final Method lazyOptionalOf;
    private final Constructor<?> inventoryWrapper;
    private final Class<?> supplierType;
    private final MethodHandle createWrapper;

    private TaczAmmoInventory() throws ReflectiveOperationException {
        supplierType = Class.forName(TaczApi.INVENTORY_SUPPLIER);
        lazyOptionalOf = TaczApi.LAZY_INVENTORY.findMethod();
        inventoryWrapper = TaczApi.INVENTORY_WRAPPER.findConstructor();
        createWrapper = MethodHandles.lookup().findVirtual(TaczAmmoInventory.class, "wrapInventory",
                MethodType.methodType(Object.class, EntityMaid.class)).bindTo(this);
    }

    private static TaczAmmoInventory load() {
        try {
            return new TaczAmmoInventory();
        } catch (ReflectiveOperationException | LinkageError e) {
            TouhouLittleMaid.LOGGER.warn("Cannot access TaCZ ammo inventory, keeping equipment slots", e);
            return null;
        }
    }

    private Object wrapInventory(EntityMaid maid) throws ReflectiveOperationException {
        return inventoryWrapper.newInstance(maid.getAvailableInv(true));
    }

    /**
     * 替换 TaCZ 查询取弹栏时使用的无方向物品栏。原有主副手和护甲方向的包装器保持原样。
     * 包装女仆物品栏的过程由惰性供应器延后到实际查询，避开实体构造时背包尚未初始化的阶段。
     */
    public static void includeBackpack(EntityMaid maid, Object[] inventories) {
        if (INSTANCE == null || inventories.length <= UNSIDED) {
            return;
        }
        try {
            // LivingEntity 构造期间背包尚未初始化，必须等到 TaCZ 第一次取弹时再创建包装器。
            Object supplier = MethodHandleProxies.asInterfaceInstance(INSTANCE.supplierType, INSTANCE.createWrapper.bindTo(maid));
            inventories[UNSIDED] = INSTANCE.lazyOptionalOf.invoke(null, supplier);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            TouhouLittleMaid.LOGGER.warn("Cannot attach maid backpack to TaCZ ammo inventory", e);
        }
    }
}
