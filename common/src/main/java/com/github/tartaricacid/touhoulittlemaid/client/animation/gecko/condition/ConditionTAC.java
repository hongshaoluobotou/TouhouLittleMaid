package com.github.tartaricacid.touhoulittlemaid.client.animation.gecko.condition;

import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/** 按枪械 ID 和动作匹配模型自带的动画，例如 tac:aim:fire$tacz:minigun。 */
public class ConditionTAC {
    private final Map<Identifier, Map<String, String>> animations = new HashMap<>();

    public void addTest(String name) {
        int separator = name.indexOf('$');
        if (!name.startsWith("tac:") || separator <= 4 || separator == name.length() - 1) {
            return;
        }
        Identifier id = Identifier.tryParse(name.substring(separator + 1));
        if (id != null) {
            animations.computeIfAbsent(id, _ -> new HashMap<>()).put(name.substring(0, separator), name);
        }
    }

    public String resolve(Identifier gunId, String action, String type) {
        var overrides = animations.get(gunId);
        if (overrides != null && overrides.containsKey(action)) {
            return overrides.get(action);
        }
        return action + switch (type) {
            case "pistol" -> ":pistol";
            case "rpg" -> ":rpg";
            default -> ":rifle";
        };
    }
}
