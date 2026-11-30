package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.client.input.MaidClientKeyHandler;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 把按键事件转发给公共的按键分发逻辑。
 *
 * <p>原版没有按键事件，这里在 {@code keyPress} 返回前触发一次。
 */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("RETURN"))
    private void tlm$onHandleKeyInput(long window, int action, KeyEvent event, CallbackInfo ci) {
        MaidClientKeyHandler.onKey(action, event);
    }
}
