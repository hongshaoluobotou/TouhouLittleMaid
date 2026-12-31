package com.github.tartaricacid.touhoulittlemaid.fabric;

import com.github.tartaricacid.touhoulittlemaid.compat.carryon.CarriedChatBubbles;
import com.github.tartaricacid.touhoulittlemaid.compat.carryon.CarryOnInteraction;
import com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.TaczCompat;
import com.github.tartaricacid.touhoulittlemaid.command.RootCommand;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MaidConfig;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MiscConfig;
import com.github.tartaricacid.touhoulittlemaid.data.MaidNumAttachment;
import com.github.tartaricacid.touhoulittlemaid.data.PowerAttachment;
import com.github.tartaricacid.touhoulittlemaid.entity.ai.goal.MaidTemptGoal;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.item.ItemChair;
import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncDataPackage;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.List;

/**
 * Fabric 端服务端玩法事件接桥。
 *
 * <p>对应 NeoForge 侧 {@code neoforge/.../event/} 下的一组 {@code @EventBusSubscriber} 监听器：
 * 女仆加入/离开世界、击杀记录、玩家死亡数据复制、弹射物友伤豁免、实体 ID 复制、船上装椅子、
 * 鞍让女仆下车、动物被女仆吸引、玩家进服数据同步，以及 {@code /tlm} 指令树注册。
 * 这些逻辑原先只在 NeoForge 端接线，Fabric 端会静默缺失。
 */
public final class FabricGameplayEvents {
    private FabricGameplayEvents() {
    }

    public static void register() {
        // /tlm 指令树
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, selection) ->
                RootCommand.register(dispatcher));

        // 实体加入/离开世界
        EntityTrackingEvents.START_TRACKING.register(CarriedChatBubbles::onStartTracking);
        ServerEntityEvents.ENTITY_LOAD.register(FabricGameplayEvents::onEntityLoad);
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            if (entity instanceof EntityMaid maid) {
                maid.onMaidRemovedFromLevel();
            }
        });

        // 女仆击杀记录
        ServerLivingEntityEvents.AFTER_DEATH.register(FabricGameplayEvents::onAfterDeath);

        // 弹射物友伤豁免
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(FabricGameplayEvents::allowDamage);

        // 玩家死亡/重生：能量点扣除与附加数据复制
        ServerPlayerEvents.COPY_FROM.register(FabricGameplayEvents::onPlayerCopyFrom);

        // 实体 ID 复制物品、船上装椅子
        UseEntityCallback.EVENT.register(FabricGameplayEvents::onUseEntity);

        // 骑女仆时用鞍让其下车
        UseItemCallback.EVENT.register(FabricGameplayEvents::onUseItem);
    }

    private static void onEntityLoad(Entity entity, ServerLevel level) {
        if (entity instanceof EntityMaid maid) {
            maid.onMaidAddedToLevel();
        } else if (entity instanceof ServerPlayer player) {
            PowerAttachment power = Platform.get().getAttachmentHelper().getData(player, InitDataAttachment.POWER_NUM);
            MaidNumAttachment maidNum = Platform.get().getAttachmentHelper().getData(player, InitDataAttachment.MAID_NUM);
            NetworkHandler.sendToClientPlayer(new SyncDataPackage(power.get(), maidNum.get()), player);
        } else if (entity instanceof Creeper creeper) {
            creeper.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.AvoidEntityGoal<>(
                    creeper, EntityMaid.class, 6, 1, 1.2));
        } else if (entity instanceof Animal animal) {
            // 先复制一遍进行遍历，避免出现 ConcurrentModificationException
            List<WrappedGoal> goals = List.copyOf(animal.goalSelector.getAvailableGoals());
            goals.stream()
                    .filter(goal -> goal.getGoal() instanceof TemptGoal)
                    .findFirst()
                    .ifPresent(goal -> {
                        if (goal.getGoal() instanceof TemptGoal temptGoal && temptGoal.mob instanceof PathfinderMob pathfinderMob) {
                            animal.goalSelector.addGoal(goal.getPriority(),
                                    new MaidTemptGoal(pathfinderMob, temptGoal.speedModifier, temptGoal.items, temptGoal.canScare));
                        }
                    });
        }
    }

    private static void onAfterDeath(LivingEntity entity, net.minecraft.world.damagesource.DamageSource source) {
        Entity causingEntity = source.getEntity();
        if (causingEntity instanceof EntityMaid maid) {
            maid.getKillRecordManager().onTargetDeath(maid, entity);
        }
    }

    private static boolean allowDamage(LivingEntity entity, net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (TaczCompat.shouldCancelFriendlyFire(entity, source)) {
            return false;
        }
        // 只处理弹射物，对应 NeoForge 的 ProjectileImpactEvent
        if (!source.is(DamageTypeTags.IS_PROJECTILE)) {
            return true;
        }
        if (!(source.getEntity() instanceof TamableAnimal thrower)) {
            return true;
        }
        if (entity instanceof TamableAnimal tameable) {
            LivingEntity owner = thrower.getOwner();
            // 同一主人，那么免伤
            if (owner != null && tameable.isOwnedBy(owner)) {
                return false;
            }
        }
        // 主人和同 Team 玩家免伤
        if (thrower.isAlliedTo(entity)) {
            return false;
        }
        Identifier registryName = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return !MaidConfig.MAID_RANGED_ATTACK_IGNORE.get().contains(registryName.toString());
    }

    private static void onPlayerCopyFrom(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        ServerLevel level = newPlayer.level();
        boolean isKeep = level.getGameRules().get(GameRules.KEEP_INVENTORY);
        PowerAttachment power = Platform.get().getAttachmentHelper().getData(oldPlayer, InitDataAttachment.POWER_NUM);
        MaidNumAttachment maidNum = Platform.get().getAttachmentHelper().getData(oldPlayer, InitDataAttachment.MAID_NUM);
        if (!alive && !isKeep) {
            power.min(MiscConfig.PLAYER_DEATH_LOSS_POWER_POINT.get().floatValue());
        }
        Platform.get().getAttachmentHelper().setData(newPlayer, InitDataAttachment.POWER_NUM, power);
        Platform.get().getAttachmentHelper().setData(newPlayer, InitDataAttachment.MAID_NUM, maidNum);
        Platform.get().getAttachmentHelper().setData(newPlayer, InitDataAttachment.CHAT_TOKENS,
                Platform.get().getAttachmentHelper().getData(oldPlayer, InitDataAttachment.CHAT_TOKENS));
    }

    private static InteractionResult onUseEntity(net.minecraft.world.entity.player.Player player,
                                                 net.minecraft.world.level.Level level,
                                                 net.minecraft.world.InteractionHand hand,
                                                 Entity target,
                                                 net.minecraft.world.phys.EntityHitResult hitResult) {
        if (player instanceof ServerPlayer serverPlayer) {
            CarryOnInteraction.onInteract(serverPlayer, hand, target);
        }
        ItemStack stack = player.getItemInHand(hand);
        // 实体 ID 复制：客户端复制逻辑在 FabricClientEvents 中，服务端只负责拦截后续交互
        if (stack.is(InitItems.ENTITY_ID_COPY.get())) {
            return InteractionResult.SUCCESS;
        }
        // 空船上装椅子
        if (level instanceof ServerLevel serverLevel
                && target instanceof Boat boat
                && boat.getPassengers().isEmpty()
                && stack.is(InitItems.CHAIR.get())) {
            EntityChair spawnChair = ItemChair.getSpawnChair(serverLevel, player, stack, target.blockPosition(), target.getXRot());
            if (spawnChair != null) {
                serverLevel.addFreshEntity(spawnChair);
                spawnChair.startRiding(target);
                stack.shrink(1);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    private static InteractionResult onUseItem(net.minecraft.world.entity.player.Player player,
                                               net.minecraft.world.level.Level level,
                                               net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player.getFirstPassenger() instanceof EntityMaid && stack.is(Items.SADDLE)) {
            player.ejectPassengers();
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
