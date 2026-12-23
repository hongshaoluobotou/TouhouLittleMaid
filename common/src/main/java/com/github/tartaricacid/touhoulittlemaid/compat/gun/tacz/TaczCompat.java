package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidEquipEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.task.TaskManager;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/** Fabric 和 NeoForge 共用的 TaCZ 入口。未安装时跳过反射，查询方法返回空值或 false。 */
public final class TaczCompat {
    private static TaczGunAccess guns;

    private TaczCompat() {
    }

    /** 应在公共初始化阶段、{@link TaskManager#init()} 构建任务列表之前调用一次。 */
    public static void init() {
        if (!Platform.get().isModLoaded("tacz")) {
            return;
        }
        try {
            guns = new TaczGunAccess();
        } catch (ReflectiveOperationException | LinkageError e) {
            TouhouLittleMaid.LOGGER.warn("Incompatible TaCZ API, skipping maid gun task", e);
            return;
        }
        TaskManager.addExtraTaskRegistrar(manager -> manager.add(new TaskGunAttack(guns)));
        Platform.get().registerEvent(MaidEquipEvent.class, event -> {
            if (event.getSlot() == EquipmentSlot.MAINHAND && isGun(event.getStack())) {
                guns.draw(event.getMaid());
            }
        });
        TaczDamage.register();
        TouhouLittleMaid.LOGGER.info("TaCZ maid gun task enabled");
    }

    public static boolean isGun(ItemStack stack) {
        return guns != null && guns.isGun(stack);
    }

    public static String gunType(ItemStack stack) {
        return guns == null ? "" : guns.gunType(stack);
    }

    @Nullable
    public static GunState readGunState(EntityMaid maid) {
        return guns == null ? null : guns.readState(maid);
    }

    /** 动画快照。aiming 包含开镜和收镜过渡，shotCooldown 为 TaCZ 同步的剩余毫秒数。 */
    public record GunState(Identifier id, String type, String fireMode, boolean reloading, boolean aiming,
                           long shotCooldown, boolean melee, boolean drawing) {
        public boolean firing() {
            return shotCooldown > 0;
        }
    }

    public static boolean isBullet(Entity entity) {
        return guns != null && TaczDamage.isBullet(entity);
    }

    /** 用于双端的承伤事件，过滤女仆对主人或盟友造成的枪伤和 TaCZ 弹体爆炸伤害。 */
    public static boolean shouldCancelFriendlyFire(Entity victim, DamageSource source) {
        return guns != null && victim instanceof Player player && source.getEntity() instanceof EntityMaid maid
                && TaczDamage.isProtectedPlayer(maid, player) && TaczDamage.isGunDamage(source);
    }
}
