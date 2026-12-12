package com.github.tartaricacid.touhoulittlemaid.fabric.compat.edible;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.impl.EdibleBlockRegistry;

import vectorwing.farmersdelight.common.block.FeastBlock;
import vectorwing.farmersdelight.common.block.PieBlock;

public final class FarmersDelightCompat {
    public static final String ID = "farmersdelight";
    private FarmersDelightCompat() {}
    public static void addFarmersDelightEdible(EdibleBlockRegistry manager) {
        manager.add(new FarmersDelightEdible());
    }
}
