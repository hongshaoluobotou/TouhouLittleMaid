package com.github.tartaricacid.touhoulittlemaid.compat.rei.altar;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;

/**
 * 祭坛配方的 REI 展示条目。
 *
 * <p>与 JEI 的 {@code AltarRecipeCategory} 对应：6 个输入 + 1 个输出 + 消耗的 power。
 * 该展示条目只在客户端内存中存在，不参与网络/存档序列化，故 {@link #getSerializer()} 返回 null。
 */
public class ReiAltarRecipeDisplay implements Display {
    public static final CategoryIdentifier<ReiAltarRecipeDisplay> ALTAR =
            CategoryIdentifier.of(IdentifierUtil.modLoc("plugin/altar"));

    private final Identifier id;
    private final List<EntryIngredient> inputs;
    private final List<EntryIngredient> outputs;
    private final float powerCost;
    private final String langKey;

    public ReiAltarRecipeDisplay(Identifier id, List<EntryIngredient> inputs, List<EntryIngredient> outputs,
                                 float powerCost, String langKey) {
        this.id = id;
        this.inputs = inputs;
        this.outputs = outputs;
        this.powerCost = powerCost;
        this.langKey = langKey;
    }

    @Override
    public List<EntryIngredient> getInputEntries() {
        return inputs;
    }

    @Override
    public List<EntryIngredient> getOutputEntries() {
        return outputs;
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return ALTAR;
    }

    @Override
    public Optional<Identifier> getDisplayLocation() {
        return Optional.of(id);
    }

    @Override
    public DisplaySerializer<? extends Display> getSerializer() {
        return null;
    }

    public float getPowerCost() {
        return powerCost;
    }

    public String getLangKey() {
        return langKey;
    }
}
