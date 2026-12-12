package com.github.tartaricacid.touhoulittlemaid.entity.passive;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidAttackEvent;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidHurtTarget;
import com.github.tartaricacid.touhoulittlemaid.api.task.IAttackTask;
import com.github.tartaricacid.touhoulittlemaid.api.task.IMaidTask;
import com.github.tartaricacid.touhoulittlemaid.api.task.IRangedAttackTask;
import com.github.tartaricacid.touhoulittlemaid.init.InitAttribute;
import com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil;
import com.github.tartaricacid.touhoulittlemaid.util.functional.TriFunction;
import com.github.tartaricacid.touhoulittlemaid.util.functional.TriPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.BiPredicate;


@MaidManagerDef(alias = "combatManager", exposeView = true)
public class MaidCombatManager {
    private final EntityMaid maid;
    private final ItemCooldowns cooldowns;

    private int passiveUseShieldTick = 0;

    public MaidCombatManager(EntityMaid maid) {
        this.maid = maid;
        this.cooldowns = new ItemCooldowns();
    }

    void tick() {
        Profiler.get().push("maidCooldowns");
        this.cooldowns.tick();
        Profiler.get().pop();
    }

    void aiStep() {
        if (this.passiveUseShieldTick > 0) {
            // 如果没有拿着盾牌，直接取消计时，避免疯狂挥手
            ItemStack offHandItem = maid.getItemInHand(InteractionHand.OFF_HAND);
            if (offHandItem.has(DataComponents.BLOCKS_ATTACKS)) {
                this.passiveUseShieldTick--;
            } else {
                this.passiveUseShieldTick = 1;
            }
            // 最后 1 tick 取消盾牌
            if (this.passiveUseShieldTick == 1 && maid.isUsingItem() && maid.getUsedItemHand() == InteractionHand.OFF_HAND) {
                maid.stopUsingItem();
            }
        }
    }

    boolean isWithinMeleeAttackRange(LivingEntity target) {
        int favorability = maid.getFavorability();
        int attackPlusDistance = maid.getFavorabilityManager().getAttackDistancePlusByPoint(favorability);
        double attackDistance = maid.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE) + attackPlusDistance;
        return maid.distanceTo(target) < attackDistance;
    }

    boolean doHurtTarget(ServerLevel level, Entity target, BiPredicate<ServerLevel, Entity> superHurtTarget) {
        MaidHurtTarget.Pre event = new MaidHurtTarget.Pre(maid, target);
        if (Platform.get().postEvent(event).isCanceled()) {
            return true;
        }

        // 调用饰品的攻击
        maid.getMaidBauble().fireEvent((b, s) -> {
            b.onMeleeAttack(maid, s, target);
            return false;
        });

        boolean result = superHurtTarget.test(level, target);
        if (result) {
            // 尝试使用横扫之刃
            this.doSweepHurt(target);
            // 调用 hurtEnemy 来实现耐久消耗和部分其他功能
            ItemStack mainHandItem = maid.getMainHandItem();
            Item item = mainHandItem.getItem();
            if (target instanceof LivingEntity livingEntity) {
                item.hurtEnemy(mainHandItem, livingEntity, maid);
                item.postHurtEnemy(mainHandItem, livingEntity, maid);
            }
        }

        MaidHurtTarget.Post postEvent = new MaidHurtTarget.Post(maid, target, result);
        Platform.get().postEvent(postEvent);

        // 部分 task 有额外伤害
        if (maid.getTask() instanceof IAttackTask attackTask && attackTask.hasExtraAttack(maid, target)) {
            boolean extraResult = attackTask.doExtraAttack(maid, target);
            return result && extraResult;
        }
        return result;
    }

    boolean hurtServer(ServerLevel level, DamageSource source, float amount,
                       TriPredicate<ServerLevel, DamageSource, Float> superHurtServer
    ) {
        if (source.getEntity() instanceof ServerPlayer player && player.gameMode.getGameModeForPlayer().isBlockPlacingRestricted()) {
            return false;
        }
        if (Platform.get().postEvent(new MaidAttackEvent(maid, source, amount)).isCanceled()) {
            return false;
        }
        if (source.getEntity() instanceof Player player && maid.isAlliedTo(player)) {
            // 主人和同 Team 玩家对自己女仆的伤害数值为 1/5，最大为 2
            amount = Math.clamp(amount / 5, 0, 2);
            return superHurtServer.test(level, source, amount);
        }
        // 使用盾牌
        if (source.is(DamageTypeTags.IS_PROJECTILE) && maid.canUseShield()) {
            boolean isUsingShield = maid.isUsingItem() && maid.getUsedItemHand() == InteractionHand.OFF_HAND;
            if (!isUsingShield) {
                maid.startUsingItem(InteractionHand.OFF_HAND);
                // 使用五秒的盾牌
                AttributeInstance attribute = maid.getAttribute(InitAttribute.MAID_PASSIVE_USE_SHIELD_TICKHolder());
                if (attribute != null) {
                    this.passiveUseShieldTick = (int) attribute.getValue();
                } else {
                    this.passiveUseShieldTick = 100;
                }
            }
        }
        return superHurtServer.test(level, source, amount);
    }

    ItemStack getProjectile(ItemStack weaponStack) {
        // 烟花只检查副手：优先检查副手有没有烟花
        if (maid.getOffhandItem().getItem() instanceof FireworkRocketItem) {
            return maid.getOffhandItem();
        }
        if (!(maid.getMainHandItem().getItem() instanceof ProjectileWeaponItem weaponItem)) {
            return ItemStack.EMPTY;
        }
        var handler = maid.getAvailableInv(true);
        int slot = ItemsUtil.findStackSlot(handler, weaponItem.getAllSupportedProjectiles());
        if (slot < 0) {
            // 不存在时，返回空
            return ItemStack.EMPTY;
        } else {
            // 拿到弹药物品
            return handler.getItem(slot);
        }
    }

    void performRangedAttack(LivingEntity target, float distanceFactor) {
        IMaidTask maidTask = maid.getTask();
        if (maidTask instanceof IRangedAttackTask rangedAttackTask) {
            // 调用饰品的攻击
            maid.getMaidBauble().fireEvent((b, s) -> {
                b.onRangedAttack(maid, s, rangedAttackTask);
                return false;
            });
            rangedAttackTask.performRangedAttack(maid, target, distanceFactor);
        }
    }

    boolean canUseShield() {
        ItemStack offhandItem = maid.getOffhandItem();
        return offhandItem.has(DataComponents.BLOCKS_ATTACKS)
               && !cooldowns.isOnCooldown(offhandItem.getItem().getDefaultInstance());
    }

    @Nullable
    ItemStack getItemBlockingWith() {
        if (!maid.getUseItem().isEmpty()) {
            BlocksAttacks blocksAttacks = maid.getUseItem().get(DataComponents.BLOCKS_ATTACKS);
            if (blocksAttacks != null) {
                return maid.getUseItem();
            }
        }
        return null;
    }

    <T> T applyItemBlocking(ServerLevel level, DamageSource source, float damage,
                            TriFunction<ServerLevel, DamageSource, Float, T> superMethod
    ) {
        boolean shouldPredicateBlockItemBreaking = maid.isBlocking();
        InteractionHand interactionhand = maid.getUsedItemHand();
        T blocked = superMethod.apply(level, source, damage);
        if (shouldPredicateBlockItemBreaking && maid.getUseItem().isEmpty()) {
            if (interactionhand == InteractionHand.MAIN_HAND) {
                maid.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            } else {
                maid.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            }
            maid.setUseItem(ItemStack.EMPTY);
        }
        return blocked;
    }

    private void doSweepHurt(Entity target) {
        ItemStack mainhandItem = maid.getItemInHand(InteractionHand.MAIN_HAND);
        boolean canSweep = mainhandItem.is(net.minecraft.tags.ItemTags.SWORDS);
        float sweepingDamageRatio = (float) maid.getAttributes().getValue(Attributes.SWEEPING_DAMAGE_RATIO);
        if (canSweep && sweepingDamageRatio > 0) {
            float baseDamage = (float) maid.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float sweepDamage = 1.0f + sweepingDamageRatio * baseDamage;
            AABB sweepRange = maid.getFavorabilityManager().getSweepRange(target, maid.getFavorability());
            List<LivingEntity> hurtEntities = maid.level.getEntitiesOfClass(LivingEntity.class, sweepRange);
            LivingEntity owner = maid.getOwner();
            for (LivingEntity entity : hurtEntities) {
                if (entity != maid && entity != target && !maid.isAlliedTo(entity) && maid.canAttack(entity) && maid.wantsToAttack(entity, owner)) {
                    float posX = Mth.sin(maid.getYRot() * ((float) Math.PI / 180F));
                    float posY = -Mth.cos(maid.getYRot() * ((float) Math.PI / 180F));
                    entity.knockback(0.4, posX, posY, maid.damageSources().mobAttack(maid), sweepDamage);
                    entity.hurt(maid.damageSources().mobAttack(maid), sweepDamage);
                }
            }
            maid.level.playSound(null, maid.getX(), maid.getY(), maid.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, maid.getSoundSource(), 1, 1);
            maid.getParticleManager().spawnSweepAttackParticle();
        }
    }

    interface View {
        MaidCombatManager getCombatManager();

        default boolean canUseShield() {
            return this.getCombatManager().canUseShield();
        }
    }
}
