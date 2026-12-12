package com.github.tartaricacid.touhoulittlemaid.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import javax.annotation.Nullable;
import java.util.Objects;
import java.util.Optional;

public record LootTableTypeCondition(Identifier lootTableType,
                                     @Nullable ResourceKey<LootTable> lootTableId,
                                     ResourceKey<LootTable> lootTableAdd) implements LootItemCondition {
    public static final MapCodec<LootTableTypeCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("loot_table_type").forGetter(m -> m.lootTableType),
            ResourceKey.codec(Registries.LOOT_TABLE).optionalFieldOf("loot_table_id").forGetter(m -> Optional.ofNullable(m.lootTableId)),
            ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("loot_table_add").forGetter(m -> m.lootTableAdd)
    ).apply(instance, (type, id, add)
            -> new LootTableTypeCondition(type, id.orElse(null), add)));

    @Override
    public MapCodec<? extends LootItemCondition> codec() {
        return CODEC;
    }

    @Override
    public boolean test(LootContext context) {
        return !isCurrentLootTable(context, lootTableAdd)
                && typeAreEquals(context) && idAreEquals(context);
    }

    /**
     * 判断当前上下文正在处理的战利品表是否为指定表
     *
     * <p>原版通过访问记录（visitedElements）判断，这里按同样的语义比较表的参数集。
     */
    private static boolean isCurrentLootTable(LootContext context, ResourceKey<LootTable> key) {
        return context.getResolver().get(key)
                .map(holder -> context.hasVisitedElement(LootContext.createVisitedEntry(holder.value())))
                .orElse(false);
    }

    private boolean typeAreEquals(LootContext context) {
        ContextKeySet expected = BuiltInRegistries.CONTEXT_KEY_SET.getValue(this.lootTableType);
        if (expected == null) {
            return false;
        }
        return context.getResolver().get(this.lootTableAdd)
                .map(lootTable -> Objects.equals(lootTable.value().getParamSet(), expected))
                .orElse(false);
    }

    private boolean idAreEquals(LootContext context) {
        if (this.lootTableId == null) {
            return true;
        }
        return isCurrentLootTable(context, this.lootTableId);
    }

//#if MC>=260400
    @Override
    public void validate(net.minecraft.world.level.storage.loot.ValidationContext context) {
        validateConstantConditions(context);
    }

    @Override
    @Nullable
    public Boolean constantValue(ConstantConditionEvaluationContext context) {
        return null;
    }
//#endif
}
