package com.github.tartaricacid.touhoulittlemaid.item.bauble;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.ILittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.bauble.IMaidBauble;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.item.bauble.*;
import com.github.tartaricacid.touhoulittlemaid.platform.registry.RegistryObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.Map;

public final class BaubleManager {
    private static Map<Identifier, IMaidBauble> BAUBLES = Maps.newHashMap();

    private BaubleManager() {
    }

    public static void init() {
        BaubleManager manager = new BaubleManager();
        BAUBLES = Maps.newHashMap();

        manager.bind(InitItems.DROWN_PROTECT_BAUBLE.get(), new DrownProtectBauble());
        manager.bind(InitItems.EXPLOSION_PROTECT_BAUBLE.get(), new ExplosionProtectBauble());
        manager.bind(InitItems.FALL_PROTECT_BAUBLE.get(), new FallProtectBauble());
        manager.bind(InitItems.FIRE_PROTECT_BAUBLE.get(), new FireProtectBauble());
        manager.bind(InitItems.MAGIC_PROTECT_BAUBLE.get(), new MagicProtectBauble());
        manager.bind(InitItems.PROJECTILE_PROTECT_BAUBLE.get(), new ProjectileProtectBauble());

        manager.bind(InitItems.MUTE_BAUBLE.get(), new MuteBauble());
        manager.bind(InitItems.NIMBLE_FABRIC.get(), new NimbleFabricBauble());
        manager.bind(InitItems.ITEM_MAGNET_BAUBLE.get(), new ItemMagnetBauble());
        manager.bind(InitItems.WIRELESS_IO.get(), new WirelessIOBauble());

        manager.bind(InitItems.ULTRAMARINE_ORB_ELIXIR.get(), new ExtraLifeBauble());
        manager.bind(Items.TOTEM_OF_UNDYING, new UndyingTotemBauble());

        for (ILittleMaid littleMaid : TouhouLittleMaid.EXTENSIONS) {
            littleMaid.bindMaidBauble(manager);
        }

        BAUBLES = ImmutableMap.copyOf(BAUBLES);
    }

    @Nullable
    public static IMaidBauble getBauble(RegistryObject<Item> item) {
        return BAUBLES.get(item.getId());
    }

    @Nullable
    public static IMaidBauble getBauble(ItemStack stack) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id == null ? null : BAUBLES.get(id);
    }

    public void bind(RegistryObject<Item> item, IMaidBauble bauble) {
        BAUBLES.put(item.getId(), bauble);
    }

    public void bind(Item item, IMaidBauble bauble) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        if (id != null) {
            BAUBLES.put(id, bauble);
        }
    }
}
