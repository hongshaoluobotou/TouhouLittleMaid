package com.github.tartaricacid.touhoulittlemaid.datapack;

import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.ChatBubbleManager;
import com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.implement.TextChatBubbleData;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.task.TaskManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.schedule.Activity;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Random;

public class KaomojiData {
    private static final Map<String, List<String>> KAOMOJI_MAP = Maps.newHashMap();

    private static final String CORE = "core";
    private static final String WORK = "work";
    private static final String IDLE = "idle";
    private static final String SLEEP = "sleep";
    private static final String HURT = "hurt";

    private static final Random RANDOM = new Random();

    public static void clear() {
        KAOMOJI_MAP.clear();
    }

    public static void merge(Map<String, List<String>> data) {
        // 工作和空闲模式的，添加上 core
        List<String> core = data.get(CORE);
        if (core != null) {
            if (data.containsKey(WORK)) {
                data.get(WORK).addAll(core);
            }
            if (data.containsKey(IDLE)) {
                data.get(IDLE).addAll(core);
            }
            data.remove(CORE);
        }
        data.keySet().forEach(key -> {
            var value = data.get(key);
            KAOMOJI_MAP.computeIfAbsent(key, k -> Lists.newArrayList()).addAll(value);
        });
    }

    public static void showRoutineKaomoji(EntityMaid maid, ChatBubbleManager bubbleManager) {
        Activity activity = maid.getScheduleDetail();
        if (activity == Activity.REST) {
            show(maid, bubbleManager, KAOMOJI_MAP.get(SLEEP));
            return;
        }
        if (activity == Activity.IDLE || maid.getTask() == TaskManager.getIdleTask()) {
            show(maid, bubbleManager, KAOMOJI_MAP.get(IDLE));
            return;
        }
        if (activity == Activity.WORK) {
            show(maid, bubbleManager, KAOMOJI_MAP.get(WORK));
        }
    }

    public static void showHurtKaomoji(EntityMaid maid, ChatBubbleManager bubbleManager) {
        show(maid, bubbleManager, KAOMOJI_MAP.get(HURT));
    }

    private static void show(EntityMaid maid, ChatBubbleManager bubbleManager, List<String> emojis) {
        String randomEmoji = getRandomEmoji(emojis);
        bubbleManager.addChatBubble(TextChatBubbleData.type2(Component.literal(randomEmoji)));
    }

    private static String getRandomEmoji(List<String> emojis) {
        if (emojis == null || emojis.isEmpty()) {
            return StringUtils.EMPTY;
        }
        int index = RANDOM.nextInt(emojis.size());
        return emojis.get(index);
    }
}
