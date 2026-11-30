package com.github.tartaricacid.touhoulittlemaid.neoforge.init;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityBroom;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair;
import com.github.tartaricacid.touhoulittlemaid.entity.monster.EntityFairy;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitAttribute;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * NeoForge 端的实体属性绑定。
 */
@EventBusSubscriber(modid = TouhouLittleMaid.MOD_ID)
public final class InitAttributeBuiltins {
    private InitAttributeBuiltins() {
    }

    /**
     * 属性注册已在公共初始化阶段完成，这里仅确保属性类被加载
     */
    public static void register() {
        InitAttribute.MAID_HUNGER.getId();
    }

    @SubscribeEvent
    public static void addEntityAttributeEvent(EntityAttributeCreationEvent event) {
        event.put(InitEntities.MAID.get(), InitAttribute.createMaidAttributes().build());
        event.put(InitEntities.FAIRY.get(), InitAttribute.createFairyAttributes().build());
        event.put(InitEntities.CHAIR.get(), LivingEntity.createLivingAttributes().build());
        event.put(InitEntities.BROOM.get(), LivingEntity.createLivingAttributes().build());
    }
}
