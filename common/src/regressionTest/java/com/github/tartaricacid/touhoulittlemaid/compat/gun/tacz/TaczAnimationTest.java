package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz;

import com.github.tartaricacid.touhoulittlemaid.client.animation.gecko.condition.ConditionTAC;
import com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.client.TaczGunPose;
import com.google.gson.JsonParser;
import net.minecraft.resources.Identifier;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.Assert.*;

public class TaczAnimationTest {
    private static final Identifier AK47 = Identifier.parse("tacz:ak47");

    @Test
    public void gunSpecificAnimationOnlyOverridesItsOwnAction() {
        var names = new ConditionTAC();
        names.addTest("tac:aim:fire$tacz:ak47");
        names.addTest("tac:hold$");
        names.addTest("tac:reload$invalid gun");
        names.addTest("tac:run:rifle");
        assertEquals("tac:aim:fire$tacz:ak47", names.resolve(AK47, new String("tac:aim:fire"), "rifle"));
        assertEquals("tac:aim:rifle", names.resolve(AK47, "tac:aim", "sniper"));
        assertEquals("tac:aim:fire:pistol", names.resolve(Identifier.parse("tacz:glock_17"), "tac:aim:fire", "pistol"));
        assertEquals("tac:reload:rpg", names.resolve(AK47, "tac:reload", "rpg"));
    }

    @Test
    public void movementAndReloadTakePriorityOverAimingAndFiring() {
        var crawling = pose(true, true, true, true, 10);
        assertEquals("tac:climb", crawling.selectHoldAnimation(-0.1f));
        assertEquals("tac:climbing:fire", crawling.selectHoldAnimation(0));
        assertEquals("tac:reload", pose(false, true, true, true, 10).selectHoldAnimation(0));
        assertEquals("tac:aim:fire", pose(false, false, true, true, 10).selectHoldAnimation(0));
        assertEquals("tac:run", pose(false, false, false, true, 0).selectHoldAnimation(0));
        assertEquals("tac:hold", pose(false, false, false, false, 0).selectHoldAnimation(0));
    }

    @Test
    public void allDefaultPosesResolveToBundledAnimations() throws IOException {
        var names = new ConditionTAC();
        try (var stream = getClass().getResourceAsStream("/assets/touhou_little_maid/animation/tac.animation.json")) {
            assertNotNull(stream);
            var animations = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .getAsJsonObject().getAsJsonObject("animations");
            animations.keySet().forEach(names::addTest);
            for (String type : List.of("pistol", "rpg", "rifle", "smg")) {
                for (String action : List.of("hold", "hold:fire", "aim", "aim:fire", "run", "reload",
                        "climb", "climbing", "climbing:fire")) {
                    var name = names.resolve(AK47, "tac:" + action, type);
                    assertTrue(name, animations.has(name));
                }
            }
            assertEquals("tac:hold$tacz:minigun", names.resolve(Identifier.parse("tacz:minigun"), "tac:hold", "mg"));
        }
    }

    private static TaczGunPose pose(boolean crawling, boolean reloading, boolean aiming, boolean sprinting, long cooldown) {
        var gun = new TaczCompat.GunState(AK47, "rifle", "AUTO", reloading, aiming, cooldown, false, false);
        return new TaczGunPose(gun, crawling, sprinting);
    }
}
