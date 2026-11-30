package com.github.tartaricacid.touhoulittlemaid.platform.fabric;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class FabricConfigStorageTest {
    @Test
    public void rejectsWrongListTypesAndElements() {
        List<String> fallback = List.of("default");
        assertSame(fallback, FabricConfigStorage.coerce("not a list", fallback));
        assertSame(fallback, FabricConfigStorage.coerce(List.of(42), fallback));
        assertSame(fallback, FabricConfigStorage.coerce(List.of(List.of("nested")), fallback));
        assertEquals(List.of("valid"), FabricConfigStorage.coerce(List.of("valid"), fallback));
        var legacyPairs = List.of(List.of("minecraft:apple", "minecraft:bowl"));
        assertEquals(legacyPairs, FabricConfigStorage.coerce(legacyPairs, fallback));
    }
}
