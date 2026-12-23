package com.github.tartaricacid.touhoulittlemaid.event;

import com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.TaczCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.MaidDamagePipeline;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 女仆承伤：在 NeoForge 的 {@link LivingDamageEvent.Pre}（护甲/魔抗之后、吸收之心之前）注入
 * 女仆自定义减伤（MaidHurtEvent → 饰品 onInjured → MaidDamageEvent），其余环节交还原版。
 *
 * <p>优先级 {@link EventPriority#HIGH}：让女仆自定义减伤先于 curios 等默认优先级监听器执行，
 * 保持“先模组减伤、再第三方减伤”的原有顺序。
 */
@EventBusSubscriber
public final class MaidDamageEventListener {
    private MaidDamageEventListener() {
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (TaczCompat.shouldCancelFriendlyFire(event.getEntity(), event.getSource())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof EntityMaid maid)) {
            return;
        }
        float reduced = MaidDamagePipeline.applyModDamageReductions(maid, event.getSource(), event.getNewDamage());
        event.setNewDamage(reduced);
    }
}
