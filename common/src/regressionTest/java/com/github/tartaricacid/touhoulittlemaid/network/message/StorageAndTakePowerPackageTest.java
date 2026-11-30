package com.github.tartaricacid.touhoulittlemaid.network.message;

import com.github.tartaricacid.touhoulittlemaid.platform.network.IPacketContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import org.junit.Test;

import static org.junit.Assert.fail;

public class StorageAndTakePowerPackageTest {
    @Test
    public void rejectsInvalidAmountsBeforeSchedulingWorldChanges() {
        IPacketContext context = new IPacketContext() {
            public boolean isClientbound() { return false; }
            public void enqueueWork(Runnable runnable) { fail("Invalid amount scheduled world changes"); }
            public Player player() { throw new AssertionError("Unexpected player access"); }
            public Object unwrap() { return null; }
        };
        for (float amount : new float[]{-1, -Float.MAX_VALUE, 0, Float.NaN,
                Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY}) {
            StorageAndTakePowerPackage.handle(new StorageAndTakePowerPackage(BlockPos.ZERO, amount, true), context);
            StorageAndTakePowerPackage.handle(new StorageAndTakePowerPackage(BlockPos.ZERO, amount, false), context);
        }
    }
}
