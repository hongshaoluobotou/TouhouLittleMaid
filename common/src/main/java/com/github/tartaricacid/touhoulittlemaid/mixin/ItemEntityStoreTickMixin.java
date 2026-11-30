package com.github.tartaricacid.touhoulittlemaid.mixin;

import com.github.tartaricacid.touhoulittlemaid.item.AbstractStoreMaidItem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 物品实体每 tick 时，回调 {@link AbstractStoreMaidItem#onStoreItemTick} 让掉落的手办/椅子等
 * 保持不死、发光、无敌，并在坠出世界底部时归位。
 *
 * <p>旧版依赖 NeoForge 的 {@code IItemExtension#onEntityItemUpdate}，迁移后逻辑平移到 common 的
 * {@code onStoreItemTick}，但缺少调用点，故在此注入。原 {@code onEntityItemUpdate} 在客户端与服务端
 * 都会被调用，这里保持两端都调，行为一致。
 */
@Mixin(ItemEntity.class)
public abstract class ItemEntityStoreTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void tlmOnStoreItemTick(CallbackInfo ci) {
        ItemEntity entity = (ItemEntity) (Object) this;
        ItemStack stack = entity.getItem();
        if (stack.getItem() instanceof AbstractStoreMaidItem storeItem) {
            storeItem.onStoreItemTick(stack, entity);
        }
    }
}
