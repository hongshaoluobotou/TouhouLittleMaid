package com.github.tartaricacid.touhoulittlemaid.platform.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.triggers.CriterionTrigger;
//#if MC<260400
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
//#endif
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * 两端通用的注册表引用。
 *
 * <p>vanilla 内置注册表直接使用 {@code BuiltInRegistries}，但部分注册表在 Fabric 上的获取方式与 NeoForge 不同
 * （例如 {@code BuiltInRegistries.LOOT_CONDITION_TYPE} 在 NeoForge 中存在，属于 NeoForge 对 vanilla 的扩展）。
 * 这里统一暴露成接口，由各加载器实现。
 */
public interface IRegistries {
    /**
     * @return 属性注册表
     */
    Registry<Attribute> attributes();

    /**
     * @return 兴趣点类型注册表
     */
    Registry<PoiType> poiTypes();

    /**
     * @return 配方序列化器注册表
     */
    Registry<RecipeSerializer<?>> recipeSerializers();

    /**
     * @return 配方类型注册表
     */
    Registry<RecipeType<?>> recipeTypes();

    /**
     * @return 配方书分类注册表
     */
    Registry<RecipeBookCategory> recipeBookCategories();

    //#if MC<260400
    /**
     * @return 命令参数类型注册表
     */
    Registry<ArgumentTypeInfo<?, ?>> commandArgumentTypes();

    /**
     * 注册命令参数类型：既要写入 {@link #commandArgumentTypes()} 注册表（供客户端按 id 反序列化），
     * 也要记录“参数类型类 -&gt; 参数类型信息”的映射（供服务端打包命令树）。
     *
     * @param id            注册名，两端必须一致
     * @param argumentClass 参数类型
     * @param info          参数类型信息
     */
    <A extends com.mojang.brigadier.arguments.ArgumentType<?>, T extends net.minecraft.commands.synchronization.ArgumentTypeInfo.Template<A>>
    void registerCommandArgumentType(net.minecraft.resources.Identifier id, Class<? extends A> argumentClass,
                                     net.minecraft.commands.synchronization.ArgumentTypeInfo<A, T> info);
    //#endif

    /**
     * @return 触发器注册表
     */
    Registry<CriterionTrigger<?>> triggers();

    /**
     * @return 数据组件类型注册表
     */
    Registry<DataComponentType<?>> dataComponents();

    /**
     * @return 战利品条件类型注册表
     */
    Registry<MapCodec<? extends LootItemCondition>> lootConditionTypes();

    /**
     * @return 战利品函数类型注册表
     */
    Registry<MapCodec<? extends LootItemFunction>> lootFunctionTypes();

    /**
     * @return 音效注册表
     */
    Registry<SoundEvent> soundEvents();
}
