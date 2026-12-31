package com.github.tartaricacid.touhoulittlemaid.client.animation.gecko.condition;

import net.minecraft.resources.Identifier;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ConditionalVehicleTest {
    @Test
    public void princessCarryMatchesIndependentlyCreatedPlayerId() {
        var vehicle = new ConditionalVehicle();
        vehicle.addTest("vehicle$minecraft:player");
        assertEquals("vehicle$minecraft:player", vehicle.resolveById(Identifier.withDefaultNamespace("player")));
        assertEquals("", vehicle.resolveById(Identifier.withDefaultNamespace("horse")));
    }
}
