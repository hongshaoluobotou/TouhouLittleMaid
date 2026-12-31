package com.github.tartaricacid.touhoulittlemaid.compat.carryon;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleManager;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.registry.CompatMods;
import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.network.message.CarryOnTutorialPacket;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public final class CarryOnInteraction {
    static final Identifier TUTORIAL = IdentifierUtil.modLoc("internal/carry_on_tutorial");
    static final String CRITERION = "shown";

    // 只保留当前连接尚未收到答复的交互。是否已经提示始终以进度为准。
    private static final Map<ServerPlayer, PendingTutorial> PENDING = new WeakHashMap<>();
    private static final int REPLY_TIMEOUT_TICKS = 200;
    private static int nextRequestId;

    record PendingTutorial(int requestId, UUID maidId, int tick) {
        boolean expired(int now) {
            return now - tick >= REPLY_TIMEOUT_TICKS;
        }

        boolean canDisplay(boolean visibleInWorld, UUID visibleCarriedId) {
            return visibleInWorld || maidId.equals(visibleCarriedId);
        }

        boolean accepts(CarryOnTutorialPacket reply, int now) {
            return reply.requestId() == requestId && reply.enabled() && !expired(now);
        }
    }

    private CarryOnInteraction() {
    }

    /** Carry On 成功抱起后会取消后续交互，因此在它处理前检查教程进度。 */
    public static void onInteract(ServerPlayer player, InteractionHand hand, Entity target) {
        if (!(target instanceof EntityMaid maid) || hand != InteractionHand.MAIN_HAND
                || !player.isShiftKeyDown() || player.isSpectator() || Platform.get().isFakePlayer(player)
                || !Platform.get().isModLoaded(CompatMods.CARRY_ON)
                || !maid.getConfigManager().isChatBubbleShow()) {
            return;
        }
        var advancement = player.level().getServer().getAdvancements().get(TUTORIAL);
        if (advancement == null || player.getAdvancements().getOrStartProgress(advancement).isDone()) {
            return;
        }
        var pending = PENDING.get(player);
        if (pending != null && !pending.expired(player.tickCount)) {
            return;
        }
        int requestId = ++nextRequestId;
        PENDING.put(player, new PendingTutorial(requestId, maid.getUUID(), player.tickCount));
        NetworkHandler.sendToClientPlayer(new CarryOnTutorialPacket(requestId, false), player);
    }

    public static void onTutorialReply(ServerPlayer player, CarryOnTutorialPacket reply) {
        var pending = PENDING.get(player);
        if (pending == null || pending.requestId() != reply.requestId()) {
            return;
        }
        PENDING.remove(player);
        if (!pending.accepts(reply, player.tickCount)) {
            return;
        }
        // 智能平板等交互可能在请求发出后收纳女仆，只有世界中的女仆或本人抱着的女仆能显示教程。
        boolean visibleInWorld = player.level().getEntity(pending.maidId()) instanceof EntityMaid maid
                && maid.isAlive() && maid.getConfigManager().isChatBubbleShow();
        if (!pending.canDisplay(visibleInWorld, CarryOnDataAccess.visibleChatBubbleMaidId(player))) {
            return;
        }
        var advancement = player.level().getServer().getAdvancements().get(TUTORIAL);
        if (advancement != null && player.getAdvancements().award(advancement, CRITERION)) {
            ChatBubbleManager.sendTextChatBubble(player, pending.maidId(), "chat_bubble.touhou_little_maid.carry_on.tutorial");
        }
    }
}
