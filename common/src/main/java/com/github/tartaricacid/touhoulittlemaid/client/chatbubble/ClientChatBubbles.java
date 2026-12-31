package com.github.tartaricacid.touhoulittlemaid.client.chatbubble;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.chatbubble.ChatBubbleRenderer;
import com.github.tartaricacid.touhoulittlemaid.compat.carryon.CarryOnDataAccess;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MaidConfig;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleDataCollection;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.registry.CompatMods;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidChatBubblePacket;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.Connection;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** 放下时实体 ID 会变，女仆 UUID 保持不变。单人消息与搬运期间的公开快照分开保存。 */
public final class ClientChatBubbles {
    // 切换维度会替换 ClientLevel，同一连接内继续使用原到期时间。
    private static final Map<Connection, Map<UUID, ClientChatBubbles>> ACTIVE = new WeakHashMap<>();

    private final ChatBubbleDataCollection personal = ChatBubbleDataCollection.getEmptyCollection();
    private ChatBubbleDataCollection carried = ChatBubbleDataCollection.getEmptyCollection();

    private static Connection connection() {
        var listener = Minecraft.getInstance().getConnection();
        return listener == null ? null : listener.getConnection();
    }

    static Map<UUID, ClientChatBubbles> session(Connection connection) {
        return ACTIVE.computeIfAbsent(connection, ignored -> new HashMap<>());
    }

    public static void receive(MaidChatBubblePacket packet) {
        var connection = connection();
        if (connection != null) {
            session(connection).computeIfAbsent(packet.maidId(), ignored -> new ClientChatBubbles())
                    .accept(packet, System.currentTimeMillis());
        }
    }

    void accept(MaidChatBubblePacket packet, long now) {
        if (packet.carriedSnapshot()) {
            carried = ChatBubbleDataCollection.getEmptyCollection();
            carried.merge(packet.remaining(), now);
        } else {
            personal.merge(packet.remaining(), now);
        }
    }

    ChatBubbleDataCollection whileCarried() {
        return visible(carried);
    }

    private boolean expired() {
        personal.update();
        carried.update();
        return personal.isEmpty() && carried.isEmpty();
    }

    ChatBubbleDataCollection visible(ChatBubbleDataCollection shared) {
        if (personal.isEmpty()) {
            return shared;
        }
        var result = shared.copy();
        result.merge(personal, 0);
        return result;
    }

    public static ChatBubbleDataCollection forMaid(EntityMaid maid, boolean beingCarried) {
        var synced = maid.getChatBubbleManager().getChatBubbleDataCollection();
        var session = ACTIVE.get(connection());
        var local = session == null ? null : session.get(maid.getUUID());
        if (local == null || local.expired()) {
            return synced;
        }
        return beingCarried ? local.whileCarried() : local.visible(synced);
    }

    public static void renderCarried(GuiGraphicsExtractor graphics) {
        var minecraft = Minecraft.getInstance();
        var session = ACTIVE.get(connection());
        if (session == null || minecraft.player == null) {
            return;
        }
        session.values().removeIf(ClientChatBubbles::expired);
        if (session.isEmpty() || !MaidConfig.GLOBAL_MAID_SHOW_CHAT_BUBBLE.get()
                || !Platform.get().isModLoaded(CompatMods.CARRY_ON)) {
            return;
        }
        var bubbles = session.get(CarryOnDataAccess.visibleChatBubbleMaidId(minecraft.player));
        if (bubbles != null) {
            ChatBubbleRenderer.submitHud(graphics, bubbles.whileCarried());
        }
    }
}
