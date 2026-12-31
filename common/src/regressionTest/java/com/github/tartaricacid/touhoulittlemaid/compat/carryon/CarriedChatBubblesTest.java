package com.github.tartaricacid.touhoulittlemaid.compat.carryon;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleDataCollection;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.TextChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.network.message.MaidChatBubblePacket;
import net.minecraft.network.chat.Component;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;

public class CarriedChatBubblesTest {
    private record Player(String dimension, UUID carriedId) {}

    @Test
    public void targetsCurrentCarrierAndRestoresLiveCollectionAfterDimensionChange() {
        var active = new CarriedChatBubbles();
        var id = UUID.randomUUID();
        var data = ChatBubbleDataCollection.getEmptyCollection();
        var waiting = TextChatBubbleData.type2(Component.literal("waiting"));
        long key = data.add(waiting);
        active.begin(id, data);
        var unrelated = new Player("overworld", null);
        var carrier = new Player("overworld", id);
        var sent = new HashMap<Player, MaidChatBubblePacket>();
        assertTrue(active.publish(id, List.of(unrelated, carrier), Player::carriedId, sent::put));
        assertEquals(1, sent.size());
        assertSame(waiting, sent.get(carrier).remaining().getFirst());
        assertSame(waiting, active.snapshot(id).remaining().getFirst());

        var moved = new Player("nether", id);
        data.remove(key);
        var answer = TextChatBubbleData.type2(Component.literal("answer"));
        data.add(answer);
        sent.clear();
        assertTrue(active.publish(id, List.of(unrelated, moved), Player::carriedId, sent::put));
        assertEquals(1, sent.size());
        assertSame(answer, sent.get(moved).remaining().getFirst());
        var placed = active.take(id);
        assertSame(data, placed);
        data.remove(data.keySet().firstLong());
        assertTrue(placed.isEmpty());
        assertNull(active.take(id));
    }

    @Test
    public void reconnectSnapshotPreservesOnlyRemainingTimeWithoutTakingBubbles() {
        var active = new CarriedChatBubbles();
        var id = UUID.randomUUID();
        var data = ChatBubbleDataCollection.getEmptyCollection();
        var live = TextChatBubbleData.type2(Component.literal("live"));
        long now = System.currentTimeMillis();
        data.put(now - 1, TextChatBubbleData.type2(Component.literal("expired")));
        data.put(now + 5000, live);
        active.begin(id, data);

        var remaining = active.snapshot(id).remaining();
        assertEquals(1, remaining.size());
        assertSame(live, remaining.getFirst());
        assertTrue(remaining.keySet().firstLong() <= 5000);
        assertSame(data, active.take(id));
        assertSame(live, data.get(now + 5000));
    }

    @Test
    public void pickupAfterFailurePublishesEmptyReplacement() {
        var active = new CarriedChatBubbles();
        var id = UUID.randomUUID();
        var data = ChatBubbleDataCollection.getEmptyCollection();
        long key = data.add(TextChatBubbleData.type2(Component.literal("waiting")));
        active.begin(id, data);
        assertFalse(active.snapshot(id).remaining().isEmpty());
        var placed = active.take(id);
        placed.remove(key);
        active.begin(id, placed);
        var carrier = new Player("overworld", id);
        var sent = new HashMap<Player, MaidChatBubblePacket>();
        assertTrue(active.publish(id, List.of(carrier), Player::carriedId, sent::put));
        assertTrue(sent.get(carrier).carriedSnapshot());
        assertTrue(sent.get(carrier).remaining().isEmpty());
    }
}
