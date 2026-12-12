package com.github.tartaricacid.touhoulittlemaid.mixin.client;

//#if MC<260400
import com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoChairEntity;
import com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoMaidEntity;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
//#else
import com.github.tartaricacid.touhoulittlemaid.client.InventoryPreview;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.RenderContextManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在玩家物品栏界面渲染实体预览时标记为「物品栏渲染」上下文。
 */
//#if MC<260400
@Mixin(InventoryScreen.class)
//#else
@Mixin(EntityPortraitWidget.class)
//#endif
public class InventoryScreenMixin {
//#if MC<260400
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
//#else
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private static void beforePreview(Entity entity, CallbackInfoReturnable<EntityRenderState> ci) {
        RenderContextManager.setRenderingInInventory(true);
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private static void afterPreview(Entity entity, CallbackInfoReturnable<EntityRenderState> ci) {
        RenderContextManager.setRenderingInInventory(false);
    }

    // 26.4 将状态提取和视角设置拆开，Gecko 必须等到后者完成才能读取朝向。
    @Inject(method = "extractEntityInInventoryFollowsMouse(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIFFFLnet/minecraft/client/renderer/entity/state/EntityRenderState;)V",
            at = @At("RETURN"))
    private static void afterPreviewRotation(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1,
                                             float size, float offsetY, float rotationScale, EntityRenderState state, CallbackInfo ci) {
        InventoryPreview.startGeckoUpdate(state);
    }
//#endif
}
