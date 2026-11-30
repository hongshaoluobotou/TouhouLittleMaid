package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.fabric.compat.viafabricplus.ViaFabricPlusCompat;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class ViaFabricPlusDisconnectedScreenMixin extends Screen {
    @Shadow @Final private DisconnectionDetails details;
    @Shadow @Final private LinearLayout layout;

    protected ViaFabricPlusDisconnectedScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/layouts/LinearLayout;arrangeElements()V"))
    private void touhouLittleMaid$addViaNotice(CallbackInfo ci) {
        if (!ViaFabricPlusCompat.shouldShowNotice(this.details.reason())) {
            return;
        }
        this.layout.addChild(new MultiLineTextWidget(Component.translatable(
                "gui.touhou_little_maid.viafabricplus.notice"), this.font)
                .setMaxWidth(this.width - 50).setCentered(true));
        this.layout.addChild(Button.builder(Component.translatable("gui.touhou_little_maid.viafabricplus.report"),
                ConfirmLinkScreen.confirmLink(this, ViaFabricPlusCompat.ISSUE_URL, false)).width(200).build());
    }
}
