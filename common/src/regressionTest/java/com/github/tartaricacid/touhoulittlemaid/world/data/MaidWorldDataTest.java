package com.github.tartaricacid.touhoulittlemaid.world.data;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.junit.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class MaidWorldDataTest {
    private static final UUID A = new UUID(0, 1);
    private static final UUID B = new UUID(0, 2);
    private static final UUID C = new UUID(0, 3);
    private static final UUID FAKE = new UUID(0, 4);

    private static MaidWorldData read(Map<UUID, UUID> aliases) {
        JsonObject json = new JsonObject();
        json.add("MaidInfos", new JsonObject());
        json.add("MaidTombstones", new JsonObject());
        json.addProperty("dirty", false);
        JsonObject legacy = new JsonObject();
        aliases.forEach((from, to) -> legacy.add(from.toString(), UUIDUtil.CODEC.encodeStart(JsonOps.INSTANCE, to).getOrThrow()));
        json.add("OwnerAliases", legacy);
        return MaidWorldData.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow();
    }

    @Test
    public void upgradingWhileRenamingPreservesPreviousHosts() {
        MaidWorldData data = read(Map.of(A, B));
        data.migrateLegacyOwnerAliases(C, B);
        assertTrue(data.isFormerHost(A));
        assertFalse(data.isFormerHost(C));
        // 旧表已清理，再次迁移不应改变结果。
        data.migrateLegacyOwnerAliases(C, B);
        assertTrue(data.isFormerHost(A));
    }

    @Test
    public void rejectsPollutedEndpointsAndCycles() {
        MaidWorldData data = read(Map.of(A, FAKE, B, C, C, B));
        data.migrateLegacyOwnerAliases(new UUID(0, 5), null);
        assertFalse(data.isFormerHost(A));
        assertFalse(data.isFormerHost(B));
        assertFalse(data.isFormerHost(C));
    }

    @Test
    public void ownerMigrationPreservesExistingIndexesAndIsIdempotent() {
        MaidWorldData data = read(Map.of());
        MaidInfo oldInfo = new MaidInfo("minecraft:overworld", BlockPos.ZERO, A,
                new UUID(1, 1), 1L, Component.literal("old"));
        MaidInfo currentInfo = new MaidInfo("minecraft:overworld", BlockPos.ZERO, B,
                new UUID(1, 2), 2L, Component.literal("current"));
        data.addInfo(oldInfo);
        data.addInfo(currentInfo);
        data.addTombstones(oldInfo);
        data.addTombstones(currentInfo);

        data.remapOwnerUuid(A, B);
        data.remapOwnerUuid(A, B);
        data.remapOwnerUuid(B, B);

        assertNull(data.getInfos(A));
        assertNull(data.getTombstones(A));
        assertEquals(2, data.getInfos(B).size());
        assertEquals(2, data.getTombstones(B).size());
        assertTrue(data.getInfos(B).contains(currentInfo));
        assertTrue(data.getTombstones(B).contains(currentInfo));
        assertTrue(data.getInfos(B).stream().allMatch(info -> B.equals(info.ownerId())));
        assertTrue(data.getTombstones(B).stream().allMatch(info -> B.equals(info.ownerId())));
    }

    @Test
    public void decodedFormerHostsRemainMutable() {
        MaidWorldData initial = read(Map.of(A, B));
        initial.migrateLegacyOwnerAliases(B, A);
        var encoded = MaidWorldData.CODEC.encodeStart(JsonOps.INSTANCE, initial).getOrThrow();
        MaidWorldData restored = MaidWorldData.CODEC.parse(JsonOps.INSTANCE, encoded).getOrThrow();
        assertTrue(restored.removeFormerHost(A));
        assertTrue(restored.addFormerHost(B));
        assertTrue(restored.isFormerHost(B));
    }
}
