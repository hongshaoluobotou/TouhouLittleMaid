package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.advancements.altar.AltarCraftTrigger;
import com.github.tartaricacid.touhoulittlemaid.advancements.maid.MaidEventTrigger;
import com.github.tartaricacid.touhoulittlemaid.advancements.rewards.GivePatchouliBookConfigTrigger;
import com.github.tartaricacid.touhoulittlemaid.advancements.rewards.GiveSmartSlabConfigTrigger;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import net.minecraft.advancements.triggers.CriterionTrigger;

import java.util.function.Supplier;

/**
 * 进度触发器注册。
 */
public final class InitTrigger {
    public static final RegistryObject<GiveSmartSlabConfigTrigger> GIVE_SMART_SLAB_CONFIG =
            register("give_smart_slab_config", GiveSmartSlabConfigTrigger::new);
    public static final RegistryObject<GivePatchouliBookConfigTrigger> GIVE_PATCHOULI_BOOK_CONFIG =
            register("give_patchouli_book_config", GivePatchouliBookConfigTrigger::new);
    public static final RegistryObject<AltarCraftTrigger> ALTAR_CRAFT =
            register("altar_craft", AltarCraftTrigger::new);
    public static final RegistryObject<MaidEventTrigger> MAID_EVENT =
            register("maid_event", MaidEventTrigger::new);

    private InitTrigger() {
    }

    @SuppressWarnings("unchecked")
    private static <T extends CriterionTrigger<?>> RegistryObject<T> register(String name, Supplier<T> factory) {
        RegistryObject<?> object = Platform.get().getRegistryHelper()
                .register(Platform.get().getRegistries().triggers(), name, factory::get);
        return (RegistryObject<T>) object;
    }
}
