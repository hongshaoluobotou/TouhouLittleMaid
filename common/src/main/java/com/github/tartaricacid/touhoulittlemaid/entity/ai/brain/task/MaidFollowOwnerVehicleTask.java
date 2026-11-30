package com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task;

import com.github.tartaricacid.touhoulittlemaid.api.mixin.IPlayerMixin;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.mixin.accessor.EntityAccessor;
import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class MaidFollowOwnerVehicleTask extends Behavior<EntityMaid> {
    private static final int RANGE = 3;
    private final float speedModifier;
    private final int stopDistance;
    private Entity ownerControlledVehicle;
    private Type type = Type.NONE;

    public MaidFollowOwnerVehicleTask(float speedModifier, int stopDistance) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED));
        this.speedModifier = speedModifier;
        this.stopDistance = stopDistance;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel worldIn, EntityMaid maid) {
        // 必须是跟随模式并且自身可以移动
        if (!this.maidStateConditions(maid)) {
            return false;
        }

        // 主人必须在场
        LivingEntity owner = maid.getOwner();
        // 防御性兜底（单人改名场景）：离线单人改昵称后，owner 引用里的旧 UUID 在世界内已无对应玩家实体，
        // maid.getOwner() 返回 null，整条跟随/上下车逻辑失效。此时若世界内只有一名玩家，且女仆确实存在
        // owner 引用、且其 UUID 是该玩家的"已知旧身份"（经 OwnerUuidRemapper 持久化的别名链解析命中），
        // 才认定该玩家为其主人，恢复随乘/上下车。
        // 注意：无主女仆（ownerRef == null，如刷怪蛋/结构生成）与"他人女仆"（ownerRef 是别人的 UUID、
        // 不在别名中）绝不在此被收养，否则会上错扫把被"顺走"。多人/局域网不启用此兜底。
        if (owner == null && worldIn.getServer() != null
                && worldIn.getServer().isSingleplayer() && !worldIn.getServer().isPublished()) {
            var players = worldIn.players();
            if (players.size() == 1) {
                Player only = players.get(0);
                if (this.ownerStateConditions(only) && this.isMaidOwnedByFormerHost(worldIn, maid, only)) {
                    owner = only;
                }
            }
        }
        if (!this.ownerStateConditions(owner) || !(owner instanceof Player player)) {
            return false;
        }

        Entity ownerControlledVehicle = owner.getControlledVehicle();
        // 额外检查一次卓越前线的载具
        if (ownerControlledVehicle == null && com.github.tartaricacid.touhoulittlemaid.api.compat.VehicleCompatRegistry.get().isVehicle(owner.getVehicle())) {
            ownerControlledVehicle = owner.getVehicle();
        }
        Entity maidVehicle = maid.getVehicle();

        // 如果主人下船（载具）了，女仆也下船。反之上船了，女仆也跟着上船
        // 当然，这个载具必须还有空位才可以
        if (ownerControlledVehicle == null) {
            // 玩家下船有大约 60 tick 冷却时间，在此时间内，一定范围内的女仆才能主动下船，避免误伤
            boolean isCooldown = ((IPlayerMixin) player).tlmInRemoveVehicleCooldown();
            boolean maidInDismountRange = maid.distanceTo(owner) < RANGE;
            // 额外检查一次卓越前线的载具
            if (com.github.tartaricacid.touhoulittlemaid.api.compat.VehicleCompatRegistry.get().isVehicle(maidVehicle)) {
                maidInDismountRange = maid.distanceTo(owner) < RANGE * 3;
            }
            if (maid.isPassenger() && isCooldown && maidInDismountRange) {
                this.type = Type.STOP;
                return true;
            }
            return false;
        }

        // 玩家和女仆同坐一艘船，不需要判断
        if (maidVehicle != null && maidVehicle == ownerControlledVehicle) {
            return false;
        }

        // 乘坐的载具不能添加新的乘客了，不执行
        if (!((EntityAccessor) ownerControlledVehicle).tlmCanAddPassenger(maid)) {
            return false;
        }

        // 女仆开始尝试骑乘载具
        // 说明（回归修正）：此处不再用 EntityBroom.canMaidRide 对"扫帚存储的 owner 字段"做二次校验。
        // 原因：跟随任务只让女仆骑乘「她的主人当前所骑的载具」（ownerControlledVehicle = owner.getControlledVehicle()，
        // 见上方第 63 行），而 owner 能被解析为非 null 的唯一前提是——女仆的主人确实就是当前骑乘者
        // （含单人改名场景下经 isMaidOwnedByFormerHost 精确收养，绝不收养无主/他人女仆）。
        // 因此"顺走无主/他人女仆"的防线已由 owner 解析（及 95de8120/dba9996b 的兜底收紧）牢牢把住，
        // 再叠一层"扫帚 owner 字段 == 女仆 owner"的判定反而会在「扫帚存储 owner 字段与当前骑乘者不一致」
        // （例如扫帚掉落物被同一玩家重新拾起放置、跨会话载具 owner 字段未随改名改写等）时误杀合法主人的女仆，
        // 导致"女仆上不去扫把"。扫帚的强归属校验仍保留在 EntityBroom.pushEntities 的自动上车路径（无 owner 绑定语境）。
        if (maid.closerThan(ownerControlledVehicle, RANGE)) {
            this.ownerControlledVehicle = ownerControlledVehicle;
            this.type = Type.RIDE;
            return true;
        } else if (!maid.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
            BehaviorUtils.setWalkAndLookTargetMemories(maid, ownerControlledVehicle, speedModifier, stopDistance);
            return false;
        }

        return false;
    }

    @Override
    protected void start(ServerLevel worldIn, EntityMaid maid, long gameTimeIn) {
        switch (this.type) {
            case RIDE -> Optional.ofNullable(this.ownerControlledVehicle).ifPresent(maid::startRiding);
            case STOP -> maid.stopRiding();
        }
    }

    @Override
    protected void stop(ServerLevel worldIn, EntityMaid maid, long gameTimeIn) {
        this.ownerControlledVehicle = null;
        this.type = Type.NONE;
    }

    private boolean canBrainMoving(EntityMaid maid) {
        // 不需要判断是否女仆正在骑乘
        return !maid.isMaidInSittingPose() && !maid.isSleeping() && !maid.isLeashed();
    }

    private boolean maidStateConditions(EntityMaid maid) {
        return !maid.isHomeModeEnable() && this.canBrainMoving(maid) && maid.isRideable();
    }

    private boolean ownerStateConditions(@Nullable LivingEntity owner) {
        return owner != null && owner.isAlive() && !owner.isSpectator() && !owner.isDeadOrDying();
    }

    /**
     * 精确判定：女仆是否应被当前（唯一）在线玩家"收养"为主人。
     *
     * <p>规则：女仆必须存在 owner 引用（无主女仆绝不收养），且其引用的 UUID 是当前单人档主
     * 曾经使用过的 UUID（{@link com.github.tartaricacid.touhoulittlemaid.util.OwnerUuidRemapper#resolveFormerOwner}
     * 只认可信来源记录的 FormerHosts，并固定解析到当前档主）。这样既覆盖"改名重进"的正常场景
     * （含女仆在当时处于未加载区块、登录时未被扫到、靠读档懒重映射还原的情形），
     * 又排除无主/他人女仆以及假人 / 访客的误收养。
     */
    private boolean isMaidOwnedByFormerHost(ServerLevel worldIn, EntityMaid maid, Player player) {
        var ref = maid.getOwnerReference();
        if (ref == null) {
            return false;
        }
        var server = worldIn.getServer();
        if (server == null) {
            return false;
        }
        UUID current = com.github.tartaricacid.touhoulittlemaid.util.OwnerUuidRemapper.resolveFormerOwner(server, ref.getUUID());
        return current != null && current.equals(player.getUUID());
    }

    enum Type {
        RIDE,
        STOP,
        NONE;
    }
}
