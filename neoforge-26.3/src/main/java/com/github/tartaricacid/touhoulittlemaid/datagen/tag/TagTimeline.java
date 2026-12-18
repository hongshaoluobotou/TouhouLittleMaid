package com.github.tartaricacid.touhoulittlemaid.datagen.tag;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.datagen.TimelinesProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TimelineTagsProvider;
import net.minecraft.tags.TimelineTags;

import java.util.concurrent.CompletableFuture;

public class TagTimeline extends TimelineTagsProvider {
    public TagTimeline(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        //#if MC>=260400
        super(output, lookupProvider);
        //#else
        super(output, lookupProvider, TouhouLittleMaid.MOD_ID);
        //#endif
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(TimelineTags.UNIVERSAL).add(TimelinesProvider.MAID_SCHEDULE);
    }
}
