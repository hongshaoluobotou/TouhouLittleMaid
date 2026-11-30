package com.github.tartaricacid.touhoulittlemaid.api.event;

import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityTombstone;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;

public class MaidTombstoneEvent extends MaidEvent {
    private final EntityMaid maid;
    private final EntityTombstone tombstone;

    public MaidTombstoneEvent(EntityMaid maid, EntityTombstone tombstone) {
        this.maid = maid;
        this.tombstone = tombstone;
    }

    public EntityMaid getMaid() {
        return maid;
    }

    public EntityTombstone getTombstone() {
        return tombstone;
    }
}
