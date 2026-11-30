package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.sdl.SDLVideo;
import org.lwjgl.system.MemoryStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.FloatBuffer;

/**
 * 修复 26.3（GLFW 换成 SDL3）之后的两处鼠标坐标问题。
 *
 * <ol>
 *     <li>Wayland 下 {@code SDL_GetGlobalMouseState} 恒为 {@code (0, 0)}，
 *     原版 {@code resyncMousePosition} 会把鼠标坐标算成 {@code (0, 0)}；
 *     这里在全局坐标不可用时改用窗口相对坐标。</li>
 *     <li>原版 {@code releaseMouse} 会把光标直接吸附到窗口正中。
 *     服务端切换容器（例如点击女仆界面的页签）会先关闭旧容器再打开新容器，
 *     客户端因此经历 {@code setScreen(null)} → {@code grabMouse()} →
 *     {@code setScreen(新界面)} → {@code releaseMouse()}，
 *     光标就会突然跳到窗口中心。这里改为释放时回到抓取前的位置。</li>
 * </ol>
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Shadow
    private double xpos;

    @Shadow
    private double ypos;

    @Shadow
    private boolean mouseGrabbed;

    @Shadow
    @Final
    private Minecraft minecraft;

    /**
     * 抓取鼠标前的窗口内坐标，用于释放时还原光标位置
     */
    @Unique
    private double tlm$savedCursorX;

    @Unique
    private double tlm$savedCursorY;

    @Unique
    private boolean tlm$hasSavedCursor;

    @Inject(method = "resyncMousePosition", at = @At("HEAD"), cancellable = true)
    private void tlm$resyncWithWindowRelativePosition(CallbackInfo ci) {
        if (this.mouseGrabbed) {
            return;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer globalX = stack.mallocFloat(1);
            FloatBuffer globalY = stack.mallocFloat(1);
            SDLMouse.SDL_GetGlobalMouseState(globalX, globalY);
            boolean wayland = "wayland".equals(SDLVideo.SDL_GetCurrentVideoDriver());
            boolean globalAvailable = globalX.get(0) != 0.0F || globalY.get(0) != 0.0F;
            if (globalAvailable && !wayland) {
                return;
            }
            FloatBuffer windowX = stack.mallocFloat(1);
            FloatBuffer windowY = stack.mallocFloat(1);
            SDLMouse.SDL_GetMouseState(windowX, windowY);
            this.xpos = windowX.get(0);
            this.ypos = windowY.get(0);
            ci.cancel();
        }
    }

    @Inject(method = "grabMouse", at = @At("HEAD"))
    private void tlm$saveCursorBeforeGrab(CallbackInfo ci) {
        // grabMouse 内部还会再调用一次 Gui#setScreen(null)，从而递归回到这里；
        // 此时光标已经被吸附到窗口正中，不能再覆盖已保存的位置
        if (this.mouseGrabbed || !this.minecraft.isWindowActive()) {
            return;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer cursorX = stack.mallocFloat(1);
            FloatBuffer cursorY = stack.mallocFloat(1);
            SDLMouse.SDL_GetMouseState(cursorX, cursorY);
            this.tlm$savedCursorX = cursorX.get(0);
            this.tlm$savedCursorY = cursorY.get(0);
            this.tlm$hasSavedCursor = true;
        }
    }

    @Inject(method = "releaseMouse", at = @At("HEAD"), cancellable = true)
    private void tlm$releaseAtSavedCursor(CallbackInfo ci) {
        // 与原版保持一致：未抓取时直接返回
        if (!this.mouseGrabbed || !this.tlm$hasSavedCursor) {
            return;
        }
        this.mouseGrabbed = false;
        this.xpos = this.tlm$savedCursorX;
        this.ypos = this.tlm$savedCursorY;
        InputConstants.releaseMouse(this.minecraft.getWindow(), this.xpos, this.ypos);
        ci.cancel();
    }
}
