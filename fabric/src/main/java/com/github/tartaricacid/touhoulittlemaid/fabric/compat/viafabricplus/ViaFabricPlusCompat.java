package com.github.tartaricacid.touhoulittlemaid.fabric.compat.viafabricplus;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import io.netty.channel.Channel;
import io.netty.util.AttributeKey;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;

import java.net.URI;

/** Native-protocol connections do not need ViaFabricPlus's legacy read queue. */
public final class ViaFabricPlusCompat {
    public static final URI ISSUE_URL = URI.create("https://github.com/hongshaoluobotou/TouhouLittleMaid/issues");
    private static volatile boolean compatibilityFailed;

    private ViaFabricPlusCompat() {
    }

    public static void onChannelActive(Channel channel) {
        compatibilityFailed = false;
        if (!FabricLoader.getInstance().isModLoaded("viafabricplus")) {
            return;
        }
        try {
            // Reflect only this soft dependency's public version accessor; never load Via on its absence.
            AttributeKey<Object> key = AttributeKey.valueOf("viafabricplus-target-version");
            Object target = channel.attr(key).get();
            if (target == null) {
                throw new IllegalStateException("ViaFabricPlus target version is unavailable");
            }
            int version = (int) target.getClass().getMethod("getVersion").invoke(target);
            if (version != SharedConstants.getCurrentVersion().protocolVersion()) {
                return;
            }
            var handler = channel.pipeline().get("via-flow-control");
            if (handler == null) {
                throw new IllegalStateException("ViaFabricPlus flow-control handler is unavailable; compatibility was not applied");
            }
            if (!handler.getClass().getName().equals(
                    "com.viaversion.viafabricplus.protocoltranslator.netty.NoReadFlowControlHandler")) {
                throw new IllegalStateException("Unexpected ViaFabricPlus flow-control handler: " + handler.getClass());
            }
            channel.pipeline().remove(handler);
            TouhouLittleMaid.LOGGER.info("Applied ViaFabricPlus native-protocol flow-control compatibility");
        } catch (ReflectiveOperationException | RuntimeException exception) {
            compatibilityFailed = true;
            TouhouLittleMaid.LOGGER.warn("Could not apply ViaFabricPlus native-protocol compatibility", exception);
        }
    }

    public static boolean shouldShowNotice(Component reason) {
        if (!compatibilityFailed) {
            return false;
        }
        String message = reason.getString();
        return message.contains("DecoderException") && (message.contains("Received unknown packet id")
                || message.contains("Failed to decode packet"));
    }
}
