package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoChairEntity;
import com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoMaidEntity;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.RenderContextManager;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在玩家物品栏界面渲染实体预览时标记为「物品栏渲染」上下文。
 */
@Mixin(InventoryScreen.class)
public class InventoryScreenMixin {
    private static final String EXTRACT_ENTITY_IN_INVENTORY =
            "extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIIFFFLnet/minecraft/world/entity/LivingEntity;)V";

    @Inject(at = @At("HEAD"), method = EXTRACT_ENTITY_IN_INVENTORY, remap = false)
    private static void beforeRenderEntityInInventoryFollowsAngle(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int size, float offsetY, float xAngle, float yAngle, LivingEntity entity, CallbackInfo ci) {
        RenderContextManager.setRenderingInInventory(true);
    }

    @Inject(at = @At("RETURN"), method = EXTRACT_ENTITY_IN_INVENTORY, remap = false)
    private static void afterRenderEntityInInventoryFollowsAngle(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1, int size, float offsetY, float xAngle, float yAngle, LivingEntity entity, CallbackInfo ci) {
        // 以后如果移除了 EntityCache 机制，可以删掉这段
        if (entity instanceof EntityMaid maid) {
            GeckoMaidEntity animatable = GeckoMaidEntity.getOrCreate(maid);
            if (animatable != null && animatable.getLastUpdateTask() != null) {
                animatable.getLastUpdateTask().start();
            }
        } else if (entity instanceof EntityChair chair
                   && chair.getAnimatableEntity() instanceof GeckoChairEntity geckoChair) {
            if (geckoChair.getLastUpdateTask() != null) {
                geckoChair.getLastUpdateTask().start();
            }
        }

        RenderContextManager.setRenderingInInventory(false);
    }
}
