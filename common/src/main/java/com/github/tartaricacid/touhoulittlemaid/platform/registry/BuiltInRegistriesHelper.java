package com.github.tartaricacid.touhoulittlemaid.platform.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.triggers.CriterionTrigger;
//#if MC<260400
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
//#endif
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * vanilla {@link BuiltInRegistries} 的实现，供两端共用的注册表引用。
 */
public class BuiltInRegistriesHelper implements IRegistries {
    @Override
    public Registry<Attribute> attributes() {
        return BuiltInRegistries.ATTRIBUTE;
    }

    @Override
    public Registry<PoiType> poiTypes() {
        return BuiltInRegistries.POINT_OF_INTEREST_TYPE;
    }

    @Override
    public Registry<RecipeSerializer<?>> recipeSerializers() {
        return BuiltInRegistries.RECIPE_SERIALIZER;
    }

    @Override
    public Registry<RecipeType<?>> recipeTypes() {
        return BuiltInRegistries.RECIPE_TYPE;
    }

    @Override
    public Registry<RecipeBookCategory> recipeBookCategories() {
        return BuiltInRegistries.RECIPE_BOOK_CATEGORY;
    }

    //#if MC<260400
    @Override
    public Registry<ArgumentTypeInfo<?, ?>> commandArgumentTypes() {
        return BuiltInRegistries.COMMAND_ARGUMENT_TYPE;
    }

    @Override
    public <A extends com.mojang.brigadier.arguments.ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>>
    void registerCommandArgumentType(net.minecraft.resources.Identifier id, Class<? extends A> argumentClass,
                                     ArgumentTypeInfo<A, T> info) {
        throw new UnsupportedOperationException("命令参数类型注册必须由各加载器实现");
    }
    //#endif

    @Override
    public Registry<CriterionTrigger<?>> triggers() {
        return BuiltInRegistries.TRIGGER_TYPES;
    }

    @Override
    public Registry<DataComponentType<?>> dataComponents() {
        return BuiltInRegistries.DATA_COMPONENT_TYPE;
    }

    @Override
    public Registry<MapCodec<? extends LootItemCondition>> lootConditionTypes() {
        return BuiltInRegistries.LOOT_CONDITION_TYPE;
    }

    @Override
    public Registry<MapCodec<? extends LootItemFunction>> lootFunctionTypes() {
        return BuiltInRegistries.LOOT_FUNCTION_TYPE;
    }

    @Override
    public Registry<SoundEvent> soundEvents() {
        return BuiltInRegistries.SOUND_EVENT;
    }
}
