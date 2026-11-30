package com.github.tartaricacid.touhoulittlemaid.compat.patchouli;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.datagen.tag.MaidBlockTags;
import net.minecraft.resources.Identifier;
import vazkii.patchouli.api.PatchouliAPI;

public final class MultiblockRegistry {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(TouhouLittleMaid.MOD_ID, "altar");
    private static final String[][] TEMPLATE = {
            {"        ", "       R", "       R", "       R", "       R", "       R", "       R", "        "},
            {"        ", "        ", "       R", "        ", "        ", "       R", "        ", "        "},
            {"        ", "       R", "       R", "       R", "       R", "       R", "       R", "        "},
            {"  O  O  ", "        ", "O      R", "        ", "        ", "O      R", "        ", "  O  O  "},
            {"  O  O  ", "        ", "O      R", "        ", "        ", "O      R", "        ", "  O  O  "},
            {"  O  O  ", "        ", "O      R", "        ", "       0", "O      R", "        ", "  O  O  "}
    };

    private MultiblockRegistry() {
    }

    public static void init() {
        PatchouliAPI.IPatchouliAPI api = PatchouliAPI.get();
        api.registerMultiblock(ID, api.makeMultiblock(TEMPLATE,
                'O', api.tagMatcher(MaidBlockTags.ALTAR_PILLAR),
                'R', api.tagMatcher(MaidBlockTags.ALTAR_TORII), ' ', api.anyMatcher()));
    }
}
