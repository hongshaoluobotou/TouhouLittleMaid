package com.github.tartaricacid.touhoulittlemaid.entity.misc;

import org.junit.Test;

import static org.junit.Assert.assertSame;

public class MonsterTypeTest {
    @Test
    public void clampsNetworkIndexesAtBothEnds() {
        assertSame(MonsterType.FRIENDLY, MonsterType.getTypeByIndex(Integer.MIN_VALUE));
        assertSame(MonsterType.FRIENDLY, MonsterType.getTypeByIndex(-1));
        assertSame(MonsterType.NEUTRAL, MonsterType.getTypeByIndex(1));
        assertSame(MonsterType.HOSTILE, MonsterType.getTypeByIndex(Integer.MAX_VALUE));
    }
}
