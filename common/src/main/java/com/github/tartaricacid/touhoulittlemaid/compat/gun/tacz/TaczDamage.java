package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidHurtEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.lang.invoke.MethodHandleProxies;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;

/** 在 TaCZ 命中前拦截主人或队友与女仆之间的误伤，伤害事件另行处理子弹和爆炸。 */
final class TaczDamage {
    private static final TagKey<DamageType> BULLETS = TagKey.create(Registries.DAMAGE_TYPE, Identifier.parse("tacz:bullets"));
    private static Class<?> bulletClass;

    private TaczDamage() {
    }

    /**
     * 先接入加载器转发的女仆承伤事件，再尝试注册 TaCZ 的命中前回调。
     * 回调注册失败时基础伤害保护仍有效。提前取消盟友命中还可阻止在伤害结算前运行的附加效果。
     */
    static void register() {
        try {
            bulletClass = Class.forName(TaczApi.BULLET);
        } catch (ClassNotFoundException | LinkageError e) {
            TouhouLittleMaid.LOGGER.warn("Cannot identify explosive TaCZ bullets", e);
        }
        // 沿用上游规则，有主女仆免疫所有枪伤。主人离线时仍有归属记录。
        Platform.get().registerEvent(MaidHurtEvent.class, event -> {
            if (event.getMaid().getOwnerReference() != null && isGunDamage(event.getSource())) {
                event.setCanceled(true);
            }
        });

        // Refabricated 的 PRE 是 Fabric Event，updated 自带同签名的事件总线。
        try {
            Class<?> callback = Class.forName(TaczApi.PRE_HIT_CALLBACK);
            var pre = TaczApi.PRE_HIT_EVENT.findStaticField();
            var listener = new PreHitListener();
            // 代理只在运行时实现 TaCZ 的接口，共享代码可以继续用 Object 接收事件。
            var onHit = MethodHandles.lookup().findVirtual(PreHitListener.class, "onHit",
                    MethodType.methodType(void.class, Object.class)).bindTo(listener);
            TaczApi.listenerRegistrationMethod(pre.getType().getName()).findMethod().invoke(pre.get(null),
                    MethodHandleProxies.asInterfaceInstance(callback, onHit));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            TouhouLittleMaid.LOGGER.warn("Cannot register TaCZ pre-hit listener, using damage events", e);
        }
    }

    private static final class PreHitListener {
        private final Method attacker, victim, cancel;

        PreHitListener() throws ReflectiveOperationException {
            attacker = TaczApi.ATTACKER.findMethod();
            victim = TaczApi.VICTIM.findMethod();
            cancel = TaczApi.CANCEL_HIT.findMethod();
        }

        void onHit(Object event) {
            try {
                Entity shooter = (Entity) attacker.invoke(event);
                Entity target = (Entity) victim.invoke(event);
                if (isAlliedPair(shooter, target) || isAlliedPair(target, shooter)) {
                    cancel.invoke(event, true);
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                TouhouLittleMaid.LOGGER.warn("Cannot check TaCZ friendly fire", e);
            }
        }
    }

    private static boolean isAlliedPair(Entity first, Entity second) {
        return first instanceof EntityMaid maid && second instanceof Player player && isProtectedPlayer(maid, player);
    }

    static boolean isProtectedPlayer(EntityMaid maid, Player player) {
        var owner = maid.getOwnerReference();
        return (owner != null && owner.matches(player)) || maid.isAlliedTo(player);
    }

    static boolean isBullet(Entity entity) {
        return bulletClass != null && bulletClass.isInstance(entity);
    }

    static boolean isGunDamage(DamageSource source) {
        return source.is(BULLETS)
                || source.is(DamageTypeTags.IS_EXPLOSION) && isBullet(source.getDirectEntity());
    }
}
