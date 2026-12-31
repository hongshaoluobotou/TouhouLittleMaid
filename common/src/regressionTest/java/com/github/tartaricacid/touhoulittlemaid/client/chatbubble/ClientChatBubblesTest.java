package com.github.tartaricacid.touhoulittlemaid.client.chatbubble;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleDataCollection;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.TextChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidChatBubblePacket;
import com.github.tartaricacid.touhoulittlemaid.entity.data.ConfigData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import org.junit.Test;

import java.util.UUID;

import static org.junit.Assert.*;

public class ClientChatBubblesTest {
    @Test
    public void personalBubbleFollowsMaidWithoutLeakingOrRestarting() {
        var id = UUID.randomUUID();
        var carrier = new ClientChatBubbles();
        var observer = new ClientChatBubbles();
        var personal = ChatBubbleDataCollection.getEmptyCollection();
        var tutorial = TextChatBubbleData.type2(Component.literal("tutorial"));
        personal.put(15000, tutorial);
        carrier.accept(new MaidChatBubblePacket(id, false, personal), 1000);

        var shared = ChatBubbleDataCollection.getEmptyCollection();
        var message = TextChatBubbleData.type2(Component.literal("hello"));
        shared.put(5000, message);
        var snapshot = new MaidChatBubblePacket(id, true, shared.remainingAt(2000));
        carrier.accept(snapshot, 2000);
        observer.accept(snapshot, 2000);
        assertSame(message, observer.whileCarried().get(5000));
        assertEquals(1, observer.whileCarried().size());
        assertSame(tutorial, carrier.whileCarried().get(16000));
        assertEquals(2, carrier.whileCarried().size());

        var placed = shared.copy();
        assertSame(tutorial, carrier.visible(placed).get(16000));
        assertEquals(2, carrier.visible(placed).size());
        assertEquals(1, observer.visible(placed).size());
        assertEquals(1, placed.size());
        assertTrue(shared.remainingAt(5000).isEmpty());
    }

    @Test
    public void updatesReplaceOnlyPublicBubbles() {
        var id = UUID.randomUUID();
        var bubbles = new ClientChatBubbles();
        var data = ChatBubbleDataCollection.getEmptyCollection();
        data.put(1000, TextChatBubbleData.type2(Component.literal("same expiry")));
        bubbles.accept(new MaidChatBubblePacket(id, false, data), 0);
        bubbles.accept(new MaidChatBubblePacket(id, true, data), 0);
        assertEquals(2, bubbles.whileCarried().size());
        bubbles.accept(new MaidChatBubblePacket(id, true, ChatBubbleDataCollection.getEmptyCollection()), 500);
        assertEquals(1, bubbles.whileCarried().size());
        assertTrue(bubbles.whileCarried().containsKey(1000));
    }

    @Test
    public void sameConnectionKeepsDeadlinesAcrossLevelsButReconnectStartsEmpty() {
        var connection = new Connection(PacketFlow.CLIENTBOUND);
        var id = UUID.randomUUID();
        var bubbles = new ClientChatBubbles();
        ClientChatBubbles.session(connection).put(id, bubbles);
        var data = ChatBubbleDataCollection.getEmptyCollection();
        data.put(15000, TextChatBubbleData.type2(Component.literal("tutorial")));
        bubbles.accept(new MaidChatBubblePacket(id, false, data), 1000);
        data = ChatBubbleDataCollection.getEmptyCollection();
        data.put(5000, TextChatBubbleData.type2(Component.literal("public")));
        bubbles.accept(new MaidChatBubblePacket(id, true, data), 2000);

        var afterTravel = ClientChatBubbles.session(connection).get(id).whileCarried();
        assertTrue(afterTravel.containsKey(16000));
        assertTrue(afterTravel.containsKey(7000));
        assertTrue(ClientChatBubbles.session(new Connection(PacketFlow.CLIENTBOUND)).isEmpty());
    }

    @Test
    public void readsBubbleSwitchFromCurrentPickupEvenWhenTutorialIsStillActive() {
        for (var key : new String[]{"fabric:attachments", "neoforge:attachments"}) {
            var entity = new CompoundTag();
            assertTrue(ConfigData.Saved.isChatBubbleShow(entity, key));
            var attachments = new CompoundTag();
            var config = new CompoundTag();
            entity.put(key, attachments);
            attachments.put("touhou_little_maid:config", config);
            config.putLong("boolean_value", ~(1L << 5));
            assertFalse(ConfigData.Saved.isChatBubbleShow(entity, key));
            config.putLong("boolean_value", 1L << 5);
            assertTrue(ConfigData.Saved.isChatBubbleShow(entity, key));
        }
    }
}
