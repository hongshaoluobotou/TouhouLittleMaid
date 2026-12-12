package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.network.message.SyncYsmMaidDataPackage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/**
 * 当玩家开始追踪某个女仆实体（即刚加入 {@code seenBy}）时，若该女仆是 YSM 模型，
 * 则同步其轮盘动画/roaming 变量到客户端。对应 NeoForge 端 {@code MaidTrackEvent} 的
 * {@code PlayerEvent.StartTracking} 逻辑。
 *
 * <p>由于 {@code updatePlayer} 在玩家已追踪时也会反复调用，这里在 HEAD 记录“注入前是否已追踪”，
 * 仅当“本次调用前未追踪、调用后已追踪”时才发送，避免重复同步。
 */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class ChunkMapTrackedEntityMixin {
    @Shadow
    @Final
    private Entity entity;

    @Shadow
    @Final
    private Set<ServerPlayerConnection> seenBy;

    @Unique
    private boolean tlm$wasTracking = false;

    @Inject(method = "updatePlayer", at = @At("HEAD"), cancellable = false)
    private void tlm$beforeUpdate(ServerPlayer player, CallbackInfo ci) {
        this.tlm$wasTracking = this.seenBy.contains(player.connection);
    }

    @Inject(method = "updatePlayer", at = @At("RETURN"))
    private void tlm$afterUpdate(ServerPlayer player, CallbackInfo ci) {
        if (!this.tlm$wasTracking && this.seenBy.contains(player.connection)
                && this.entity instanceof EntityMaid maid && maid.isYsmModel()) {
            NetworkHandler.sendToClientPlayer(new SyncYsmMaidDataPackage(maid.getId(), maid.rouletteAnim, maid.rouletteAnimPlaying, maid.roamingVars), player);
        }
    }
}
