package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.loot.LootTableTypeCondition;
import com.github.tartaricacid.touhoulittlemaid.loot.SetInitMaidOwnerFunction;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * 战利品条件与函数注册。
 */
public final class InitLootModifier {
    public static final RegistryObject<MapCodec<? extends LootItemCondition>> LOOT_TABLE_TYPE =
            InitHelper.register(Platform.get().getRegistries().lootConditionTypes(), "loot_table_type",
                    id -> LootTableTypeCondition.CODEC);

    public static final RegistryObject<MapCodec<? extends LootItemFunction>> SET_INIT_MAID_OWNER_FUNCTION =
            InitHelper.register(Platform.get().getRegistries().lootFunctionTypes(), "set_init_maid_owner",
                    id -> SetInitMaidOwnerFunction.CODEC);

    private InitLootModifier() {
    }
}
