package com.github.tartaricacid.touhoulittlemaid.init.registry;

import com.github.tartaricacid.touhoulittlemaid.compat.curios.CuriosCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.immersivemelodies.server.ImmersiveMelodiesServerCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.patchouli.PatchouliCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.sbackpack.SBackpackCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.tbackpack.TBackpackCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.top.NeoForgeTopPlugin;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;

@EventBusSubscriber()
public final class CompatRegistry {
    public static final String TOP = CompatMods.TOP;
    public static final String PATCHOULI = CompatMods.PATCHOULI;
    public static final String CLOTH_CONFIG = CompatMods.CLOTH_CONFIG;
    public static final String SBACKPACK = CompatMods.SBACKPACK;
    public static final String TBACKPACK = CompatMods.TBACKPACK;
    public static final String CURIOS = CompatMods.CURIOS;
    public static final String IMMERSIVE_MELODIES = CompatMods.IMMERSIVE_MELODIES;

    @SubscribeEvent
    public static void onEnqueue(final InterModEnqueueEvent event) {
        event.enqueueWork(() -> checkModLoad(TOP,
                () -> InterModComms.sendTo(TOP, "getTheOneProbe", NeoForgeTopPlugin::new)));
        event.enqueueWork(() -> checkModLoad(PATCHOULI, PatchouliCompat::init));
        event.enqueueWork(() -> checkModLoad(CURIOS, CuriosCompat::init));
        event.enqueueWork(() -> checkModLoad(SBACKPACK, SBackpackCompat::init));
        event.enqueueWork(() -> checkModLoad(TBACKPACK, TBackpackCompat::init));
        event.enqueueWork(() -> checkModLoad(IMMERSIVE_MELODIES, ImmersiveMelodiesServerCompat::init));
    }

    private static void checkModLoad(String modId, Runnable runnable) {
        if (ModList.get().isLoaded(modId)) {
            runnable.run();
        }
    }
}
