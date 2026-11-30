package com.github.tartaricacid.touhoulittlemaid.entity.passive;

import com.github.tartaricacid.touhoulittlemaid.api.event.MaidDamageEvent;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidHurtEvent;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.world.damagesource.DamageSource;
import org.apache.commons.lang3.mutable.MutableFloat;

/**
 * 女仆自定义减伤链路（加载器无关）。
 *
 * <p>在已扣除护甲/魔抗后的伤害基础上，依次应用 {@link MaidHurtEvent} → 饰品 {@code onInjured}
 * → {@link MaidDamageEvent}，返回最终伤害值。吸收之心由原版 {@code actuallyHurt} 在此之后处理。
 *
 * <p>取消语义映射为返回 {@code 0}；所有中间值都会 {@code Math.max(0, ...)}，避免把负值喂给
 * {@code DamageContainer#setNewDamage} 或 {@code setHealth}。
 */
public final class MaidDamagePipeline {
    private MaidDamagePipeline() {
    }

    public static float applyModDamageReductions(EntityMaid maid, DamageSource source, float amount) {
        amount = Math.max(0.0F, amount);

        MaidHurtEvent maidHurtEvent = new MaidHurtEvent(maid, source, amount);
        if (Platform.get().postEvent(maidHurtEvent).isCanceled()) {
            return 0.0F;
        }
        amount = Math.max(0.0F, maidHurtEvent.getAmount());

        MutableFloat newDamage = new MutableFloat(amount);
        boolean baubleCancel = maid.getMaidBauble().fireEvent(
                (b, s) -> b.onInjured(maid, s, source, newDamage));
        amount = Math.max(0.0F, newDamage.getValue());
        if (baubleCancel || amount <= 0.0F) {
            return 0.0F;
        }

        MaidDamageEvent maidDamageEvent = new MaidDamageEvent(maid, source, amount);
        if (Platform.get().postEvent(maidDamageEvent).isCanceled()) {
            return 0.0F;
        }
        return Math.max(0.0F, maidDamageEvent.getAmount());
    }
}
