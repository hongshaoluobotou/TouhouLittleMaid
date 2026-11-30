package com.github.tartaricacid.touhoulittlemaid.event;

import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MaidConfig;
import com.google.common.collect.Lists;
import net.minecraft.core.registries.BuiltInRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 女仆禁食物品的正则列表缓存。
 *
 * <p>配置中允许使用正则表达式批量匹配物品 ID，这里在配置加载完成后展开成具体 ID 列表。
 * 配置加载事件本身属于各加载器，见对应模块的事件监听。
 */
public final class MaidMealRegexCache {
    public static List<String> HEAL_MEAL_REGEX = Lists.newArrayList();
    public static List<String> HOME_MEAL_REGEX = Lists.newArrayList();
    public static List<String> WORK_MEAL_REGEX = Lists.newArrayList();

    private MaidMealRegexCache() {
    }

    /**
     * 依据当前配置重建三个正则列表
     */
    public static void reload() {
        handleConfig(MaidConfig.MAID_HEAL_MEALS_BLOCK_LIST_REGEX.get(), HEAL_MEAL_REGEX);
        handleConfig(MaidConfig.MAID_HOME_MEALS_BLOCK_LIST_REGEX.get(), HOME_MEAL_REGEX);
        handleConfig(MaidConfig.MAID_WORK_MEALS_BLOCK_LIST_REGEX.get(), WORK_MEAL_REGEX);
    }

    public static void handleConfig(List<? extends String> config, List<String> output) {
        output.clear();
        output.addAll(getMatchedList(config));
    }

    private static @NotNull List<String> getMatchedList(List<? extends String> matchList) {
        List<String> list = Lists.newArrayList();
        for (String match : matchList) {
            // 每个正则只编译一次；遍历整个物品注册表做整串匹配（matches 而非 find，保持原语义）
            Pattern pattern = Pattern.compile(match);
            BuiltInRegistries.ITEM.getAny().stream()
                    .filter(id -> pattern.matcher(id.toString()).matches())
                    .forEach(e -> list.add(e.toString()));
        }
        return list;
    }
}
