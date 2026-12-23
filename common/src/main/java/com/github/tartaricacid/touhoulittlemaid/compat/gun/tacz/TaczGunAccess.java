package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.lang.invoke.VarHandle;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import static com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.TaczApi.*;

/** 三条移植线共用的枪械接口。只缓存反射成员，枪包重载后需要重新查询索引。 */
final class TaczGunAccess {
    private final Class<?> gunClass;
    private final Method gunIdMethod, commonGunIndex, gunTypeMethod, aimProgress;
    private final Method drawMethod, aimMethod, isAimingMethod, shootMethod, boltMethod, reloadMethod;
    private final @Nullable Method fireModeMethod, useInventoryAmmo, useDummyAmmo, canReload;
    private final @Nullable Method isAmmoOfGun;
    private final @Nullable DrawState drawState;
    private final @Nullable Method reloadState, reloadRemaining, shotCooldown, meleeCooldown, drawCooldown;
    private final Set<Method> reportedFailures = ConcurrentHashMap.newKeySet();

    /**
     * 初始化时解析枪械识别、瞄准和射击需要的接口。缺少必要成员时抛出异常，
     * 由兼容入口跳过任务注册。可选成员单独处理，缺失时只关闭相应的辅助能力。
     */
    TaczGunAccess() throws ReflectiveOperationException {
        gunClass = GUN_ID.ownerClass();
        gunIdMethod = GUN_ID.findMethod();
        fireModeMethod = optionalMethod(FIRE_MODE);
        useInventoryAmmo = optionalMethod(USE_INVENTORY_AMMO);
        useDummyAmmo = optionalMethod(USE_DUMMY_AMMO);
        canReload = optionalMethod(CAN_RELOAD);
        isAmmoOfGun = optionalMethod(IS_AMMO_OF_GUN);
        commonGunIndex = COMMON_GUN_INDEX.findMethod();
        gunTypeMethod = GUN_TYPE.findMethod();

        // TaCZ 将 IGunOperator 混入 LivingEntity，方法可直接在女仆上调用。
        if (!DRAW.ownerClass().isAssignableFrom(LivingEntity.class)) {
            throw new ReflectiveOperationException("TaCZ did not apply IGunOperator to LivingEntity");
        }
        drawState = DrawState.find();
        drawMethod = DRAW.findMethod();
        aimMethod = AIM.findMethod();
        isAimingMethod = IS_AIMING.findMethod();
        shootMethod = SHOOT.findMethod();
        boltMethod = BOLT.findMethod();
        reloadMethod = RELOAD.findMethod();
        aimProgress = AIM_PROGRESS.findMethod();

        // 各动画标志独立降级，缺失时只关闭对应动作。
        reloadState = optionalMethod(SYNCED_RELOAD);
        reloadRemaining = reloadState == null ? null : optionalMethod(RELOAD_REMAINING);
        shotCooldown = optionalMethod(SHOT_COOLDOWN);
        meleeCooldown = optionalMethod(MELEE_COOLDOWN);
        drawCooldown = optionalMethod(DRAW_COOLDOWN);
    }

    @Nullable
    private static Method optionalMethod(Member member) {
        try {
            return member.findMethod();
        } catch (ReflectiveOperationException | LinkageError e) {
            TouhouLittleMaid.LOGGER.warn("Optional TaCZ method unavailable: {}.{}", member.owner(), member.name());
            return null;
        }
    }

    private record DrawState(Method dataHolder, VarHandle currentGunItem) {
        @Nullable
        static DrawState find() {
            try {
                return new DrawState(DATA_HOLDER.findMethod(), CURRENT_GUN.findVariable());
            } catch (ReflectiveOperationException | LinkageError e) {
                TouhouLittleMaid.LOGGER.warn("Cannot inspect TaCZ draw state, drawing when combat starts");
                return null;
            }
        }
    }

    boolean isGun(ItemStack stack) {
        return !stack.isEmpty() && gunClass.isInstance(stack.getItem());
    }

    /**
     * 可选成员缺失或调用失败时返回空值。行为与渲染都可能频繁调用同一个方法，
     * 对每个失败的方法只记录一次异常，由调用方按各自需要处理空值。
     */
    @Nullable
    private Object invoke(@Nullable Method method, @Nullable Object receiver, Object... args) {
        if (method == null) {
            return null;
        }
        try {
            return method.invoke(receiver, args);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            if (reportedFailures.add(method)) {
                TouhouLittleMaid.LOGGER.error("Failed to call TaCZ method {}", method, e);
            }
            return null;
        }
    }

    private Number invokeNumber(@Nullable Method method, @Nullable Object receiver) {
        return receiver != null && invoke(method, receiver) instanceof Number value ? value : 0;
    }

    @Nullable
    Identifier gunId(ItemStack stack) {
        return isGun(stack) && invoke(gunIdMethod, stack.getItem(), stack) instanceof Identifier id ? id : null;
    }

    String gunType(ItemStack stack) {
        return gunTypeById(gunId(stack));
    }

    String gunTypeById(@Nullable Identifier id) {
        if (id == null || !(invoke(commonGunIndex, null, id) instanceof Optional<?> index) || index.isEmpty()) {
            return "";
        }
        return invoke(gunTypeMethod, index.get()) instanceof String type ? type : "";
    }

    String fireMode(ItemStack stack) {
        Object mode = invoke(fireModeMethod, stack.getItem(), stack);
        return mode instanceof Enum<?> value && !value.name().equals("UNKNOWN") ? value.name() : "";
    }

    /** 提取动画要用的数据。快照只存标量和枪械 ID，异步动画无需再访问女仆或 TaCZ。 */
    @Nullable
    TaczCompat.GunState readState(EntityMaid maid) {
        ItemStack stack = maid.getMainHandItem();
        Identifier id = gunId(stack);
        if (id == null) {
            return null;
        }
        String type = gunTypeById(id);
        Object state = invoke(reloadState, maid);
        return new TaczCompat.GunState(id, type, fireMode(stack), invokeNumber(reloadRemaining, state).longValue() > 0,
                aimingProgress(maid) > 0, invokeNumber(shotCooldown, maid).longValue(),
                invokeNumber(meleeCooldown, maid).longValue() > 0, invokeNumber(drawCooldown, maid).longValue() > 0);
    }

    /** 未拔枪时 currentGunItem 为空。无法读取该字段时仅在进入战斗时补一次拔枪，避免每 tick 重置瞄准进度。 */
    void drawIfNeeded(EntityMaid maid) {
        if (drawState != null) {
            Object holder = invoke(drawState.dataHolder(), maid);
            if (holder != null && drawState.currentGunItem().get(holder) != null) {
                return;
            }
        }
        draw(maid);
    }

    void draw(EntityMaid maid) {
        invoke(drawMethod, maid, (Supplier<ItemStack>) maid::getMainHandItem);
    }

    void aim(EntityMaid maid, boolean aiming) {
        invoke(aimMethod, maid, aiming);
    }

    /** TaCZ 当前是否在请求开镜。判断能否使用瞄准精度时还要检查 {@link #aimingProgress}。 */
    boolean isAiming(EntityMaid maid) {
        return Boolean.TRUE.equals(invoke(isAimingMethod, maid));
    }

    float aimingProgress(EntityMaid maid) {
        return invokeNumber(aimProgress, maid).floatValue();
    }

    @Nullable
    TaczShootResult shoot(EntityMaid maid, float pitch, float yaw) {
        Object result = invoke(shootMethod, maid, (Supplier<Float>) () -> pitch, (Supplier<Float>) () -> yaw);
        return TaczShootResult.from(result);
    }

    void bolt(EntityMaid maid) {
        invoke(boltMethod, maid);
    }

    /**
     * 处理 TaCZ 返回的 {@code NO_AMMO}。直读型枪械从背包取弹，因此这里只请求弹药。
     * 普通枪械先检查 TaCZ 原生弹源，只有确认原生弹源无法供弹时才尝试从外部补充实体弹药，
     * 随后由 TaCZ 执行换弹。返回值用于选择重试间隔，换弹完成状态仍由 TaCZ 同步。
     */
    boolean replenishAmmo(EntityMaid maid) {
        ItemStack gun = maid.getMainHandItem();
        Object item = gun.getItem();
        Object direct = invoke(useInventoryAmmo, item, gun);
        if (Boolean.TRUE.equals(direct)) {
            // 直读枪只有在背包无弹时才返回 NO_AMMO，不执行换弹动作。
            return requestAmmo(maid, gun);
        }

        // 普通枪的 NO_AMMO 只表示弹匣为空。让 TaCZ 检查弹药箱、无限备弹和自定义弹源。
        // 检查接口失效时仍允许原生换弹，但不搬动外部物品。
        boolean needsAmmo = Boolean.FALSE.equals(direct) && canReload != null
                && canReload.getDeclaringClass().isInstance(item)
                && Boolean.FALSE.equals(invoke(canReload, item, maid, gun));
        if (needsAmmo && !requestAmmo(maid, gun)) {
            return false;
        }
        invoke(reloadMethod, maid);
        return true;
    }

    private boolean requestAmmo(EntityMaid maid, ItemStack gun) {
        // 虚拟备弹不能用实体子弹补充。只有确认使用实体弹药时才触发 MaidRequestItemEvent。
        if (isAmmoOfGun == null || !Boolean.FALSE.equals(invoke(useDummyAmmo, gun.getItem(), gun))) {
            return false;
        }
        return ItemsUtil.findStackSlot(maid.getAvailableInv(true), ammo -> !ammo.isEmpty()
                && isAmmoOfGun.getDeclaringClass().isInstance(ammo.getItem())
                && Boolean.TRUE.equals(invoke(isAmmoOfGun, ammo.getItem(), gun, ammo))) >= 0;
    }
}
