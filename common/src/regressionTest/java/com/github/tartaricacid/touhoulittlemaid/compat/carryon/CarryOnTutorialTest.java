package com.github.tartaricacid.touhoulittlemaid.compat.carryon;

import com.github.tartaricacid.touhoulittlemaid.network.message.CarryOnTutorialPacket;
import com.google.gson.JsonParser;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementRequirements;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.*;

public class CarryOnTutorialTest {
    @Test
    public void onlyCurrentEnabledClientReplyAllowsGrant() {
        var request = new CarryOnInteraction.PendingTutorial(7, UUID.randomUUID(), 100);
        assertFalse(request.accepts(new CarryOnTutorialPacket(7, false), 101));
        assertFalse(request.accepts(new CarryOnTutorialPacket(6, true), 101));
        assertFalse(request.accepts(new CarryOnTutorialPacket(7, true), 300));
        var retry = new CarryOnInteraction.PendingTutorial(8, request.maidId(), 301);
        assertTrue(retry.accepts(new CarryOnTutorialPacket(8, true), 302));
    }

    @Test
    public void storedMaidCannotConsumeTutorialOnReply() {
        var request = new CarryOnInteraction.PendingTutorial(7, UUID.randomUUID(), 100);
        assertFalse(request.canDisplay(false, null));
        assertFalse(request.canDisplay(false, UUID.randomUUID()));
        assertTrue(request.canDisplay(false, request.maidId()));
        assertTrue(request.canDisplay(true, null));
    }

    @Test
    public void tutorialIsHiddenAndCanOnlyBeGrantedManually() throws IOException {
        var id = CarryOnInteraction.TUTORIAL;
        var path = "/data/" + id.getNamespace() + "/advancement/" + id.getPath() + ".json";
        try (var stream = getClass().getResourceAsStream(path)) {
            assertNotNull(stream);
            var json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            assertFalse(json.has("display"));
            var criteria = json.getAsJsonObject("criteria");
            assertEquals(1, criteria.size());
            assertEquals("minecraft:impossible", criteria.getAsJsonObject(CarryOnInteraction.CRITERION).get("trigger").getAsString());
        }
    }

    @Test
    public void tutorialCanBeGrantedAgainAfterRevocation() {
        var progress = new AdvancementProgress();
        var criterion = CarryOnInteraction.CRITERION;
        progress.update(AdvancementRequirements.allOf(List.of(criterion)));
        assertTrue(progress.grantProgress(criterion));
        assertTrue(progress.isDone());
        assertFalse(progress.grantProgress(criterion));
        assertTrue(progress.revokeProgress(criterion));
        assertTrue(progress.grantProgress(criterion));
    }
}
