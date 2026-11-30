package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.mixin.accessor.EntityAccessor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "vazkii.patchouli.client.book.page.PageEntity", remap = false)
public abstract class PatchouliPageEntityMixin {
    @Unique
    private static int tlm$nextPreviewId = -2;

    // Patchouli creates detached entities; 26.3 render-state extraction requires an assigned ID.
    // Do not call getId() to test it: that method throws for unassigned entities.
    @Inject(method = "renderEntity", at = @At("HEAD"))
    private static void tlm$assignPreviewId(GuiGraphicsExtractor graphics, Entity entity,
                                          int x, int y, int mouseX, int mouseY,
                                          float scale, float rotation, float offset, float partialTicks,
                                          CallbackInfo ci) {
        if (((EntityAccessor) entity).tlmGetRawId() == Entity.INVALID_ENTITY_ID) {
            entity.setId(tlm$nextPreviewId--);
        }
    }
}
