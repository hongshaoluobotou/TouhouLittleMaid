package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitAttribute;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Objects;

/** 每次尝试射击前先处理拔枪和瞄准，再根据 TaCZ 返回的结果安排拉栓或换弹。 */
final class GunShootTargetTask extends Behavior<EntityMaid> {
    private static final int RETRY_DELAY = 100;
    private final TaczGunAccess guns;
    private ItemStack lastGun = ItemStack.EMPTY;
    private @Nullable Identifier lastGunId;
    private int cooldown;

    GunShootTargetTask(TaczGunAccess guns) {
        super(Map.of(MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT));
        this.guns = guns;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, EntityMaid maid) {
        return guns.isGun(maid.getMainHandItem())
                && maid.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).filter(maid::canSee).isPresent();
    }

    @Override
    protected boolean canStillUse(ServerLevel level, EntityMaid maid, long gameTime) {
        return checkExtraStartConditions(level, maid);
    }

    @Override
    protected boolean timedOut(long gameTime) {
        // 低攻速下两枪间隔可能超过 1200 刻。由 canStillUse 判断脱战，避免定时重启清空冷却。
        return false;
    }

    @Override
    protected void start(ServerLevel level, EntityMaid maid, long gameTime) {
        maid.setSwingingArms(true);
        // 未拔枪时 TaCZ 会将瞄准进度归零，不能用实际射击探测拔枪状态。
        guns.drawIfNeeded(maid);
    }

    @Override
    protected void tick(ServerLevel level, EntityMaid maid, long gameTime) {
        LivingEntity target = maid.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElseThrow();
        maid.getLookControl().setLookAt(target);
        // 换枪可以保留攻击目标。只比较栈引用和枪械 ID，开火引起的弹量变化不重置冷却。
        ItemStack gun = maid.getMainHandItem();
        Identifier id = guns.gunId(gun);
        if (gun != lastGun || !Objects.equals(id, lastGunId)) {
            lastGun = gun;
            lastGunId = id;
            cooldown = 0;
        }
        if (cooldown > 0 && --cooldown > 0) {
            return;
        }
        // 攻速为零时暂停射击，保留目标，属性恢复后可以继续开火。
        var speed = maid.getAttribute(InitAttribute.MAID_GUN_ATTACK_SPEEDHolder());
        double multiplier = speed == null ? 1.0 : speed.getValue();
        if (multiplier > 0) {
            cooldown = tryShoot(maid, target, multiplier);
        }
    }

    /**
     * 先按枪种和目标距离决定是否开镜，再等到 TaCZ 同步的瞄准进度抵达对应端点。
     * 一次调用至多执行一次实际射击。若 TaCZ 要求拔枪、拉栓或补弹，则发起动作并推迟下一次尝试。
     * 成功开火后才按攻速缩放间隔，TaCZ 动作自身的计时保持原样。
     *
     * @return 下一次尝试射击前需要等待的游戏刻数
     */
    private int tryShoot(EntityMaid maid, LivingEntity target, double attackSpeed) {
        String type = guns.gunTypeById(lastGunId);
        if (type.isEmpty()) {
            return RETRY_DELAY;
        }
        boolean shouldAim = "sniper".equals(type) || maid.distanceTo(target) > maid.getHomeRadius();
        if (guns.isAiming(maid) != shouldAim) {
            guns.aim(maid, shouldAim);
            return 1;
        }
        // 配件会改变开镜耗时，以 TaCZ 判定散布时使用的同步进度为准。
        if (guns.aimingProgress(maid) != (shouldAim ? 1.0f : 0.0f)) {
            return 1;
        }

        double dx = target.getX() - maid.getX();
        double dy = target.getEyeY() - maid.getEyeY();
        double dz = target.getZ() - maid.getZ();
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)));
        float yaw = (float) -Math.toDegrees(Math.atan2(dx, dz));
        // 攻速只影响成功射击后的间隔。动作由 TaCZ 自己计时，避免按枪包基础时长猜测配件修正后的进度。
        return switch (guns.shoot(maid, pitch, yaw)) {
            case SUCCESS -> {
                int interval = switch (guns.fireMode(lastGun)) {
                    case "SEMI", "BURST" -> 10 + maid.getRandom().nextInt(5);
                    default -> 2;
                };
                yield Math.max(1, (int) (interval / attackSpeed));
            }
            case NOT_DRAW -> {
                guns.draw(maid);
                yield 2;
            }
            case NEED_BOLT -> {
                guns.bolt(maid);
                yield 2;
            }
            case NO_AMMO -> guns.replenishAmmo(maid) ? 2 : 20;
            case COOL_DOWN, IS_DRAWING, IS_BOLTING, IS_RELOADING, IS_SPRINTING, IS_MELEE, OVERHEATED -> 2;
            case null -> RETRY_DELAY;
            case ID_NOT_EXIST, NOT_GUN -> RETRY_DELAY;
            case UNKNOWN -> 10;
        };
    }

    @Override
    protected void stop(ServerLevel level, EntityMaid maid, long gameTime) {
        lastGun = ItemStack.EMPTY;
        lastGunId = null;
        cooldown = 0;
        maid.setSwingingArms(false);
        maid.setAiming(false);
        guns.aim(maid, false);
    }
}
