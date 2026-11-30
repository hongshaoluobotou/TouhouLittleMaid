package com.github.tartaricacid.touhoulittlemaid.client.animation.script;

import com.github.tartaricacid.touhoulittlemaid.api.animation.IMaidData;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.util.BiomeCacheUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

/**
 * 女仆脚本数据包装类。上游基于 {@code IMaid}；本分支直接包装 {@link EntityMaid}。
 */
public final class EntityMaidWrapper implements IMaidData {
    private final WorldWrapper world = new WorldWrapper();
    private final float[] handRotation = new float[]{0, 0, 0};
    private float swingProgress;
    private boolean isRiding;
    private EntityMaid maid;

    public void setData(EntityMaid maid, float swingProgress, boolean isRiding) {
        this.maid = maid;
        this.swingProgress = swingProgress;
        this.isRiding = isRiding;
        this.world.setData(maid.level());
    }

    public void clearData() {
        this.maid = null;
        this.world.clearData();
    }

    @Override
    public WorldWrapper getWorld() {
        return world;
    }

    private Identifier itemId(EquipmentSlot slot) {
        return BuiltInRegistries.ITEM.getKey(maid.getItemBySlot(slot).getItem());
    }

    @Override
    public String getTask() {
        return maid.getTask().getUid().toString();
    }

    @Override
    public boolean hasHelmet() {
        return !maid.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
    }

    @Override
    public String getHelmet() {
        return itemId(EquipmentSlot.HEAD).toString();
    }

    @Override
    public boolean hasChestPlate() {
        return !maid.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
    }

    @Override
    public String getChestPlate() {
        return itemId(EquipmentSlot.CHEST).toString();
    }

    @Override
    public boolean hasLeggings() {
        return !maid.getItemBySlot(EquipmentSlot.LEGS).isEmpty();
    }

    @Override
    public String getLeggings() {
        return itemId(EquipmentSlot.LEGS).toString();
    }

    @Override
    public boolean hasBoots() {
        return !maid.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }

    @Override
    public String getBoots() {
        return itemId(EquipmentSlot.FEET).toString();
    }

    @Override
    public boolean hasItemMainhand() {
        return maid.getMainHandItem().isEmpty();
    }

    @Override
    public String getItemMainhand() {
        return BuiltInRegistries.ITEM.getKey(maid.getMainHandItem().getItem()).toString();
    }

    @Override
    public boolean hasItemOffhand() {
        return maid.getOffhandItem().isEmpty();
    }

    @Override
    public String getItemOffhand() {
        return BuiltInRegistries.ITEM.getKey(maid.getOffhandItem().getItem()).toString();
    }

    @Override
    public boolean isBegging() {
        return maid.isBegging();
    }

    @Override
    public boolean isSwingingArms() {
        return maid.isSwingingArms();
    }

    @Override
    public boolean isRiding() {
        return isRiding;
    }

    @Override
    public boolean isSitting() {
        return maid.isMaidInSittingPose();
    }

    @Override
    public boolean hasBackpack() {
        return maid.hasBackpack();
    }

    @Override
    @Deprecated
    public int getBackpackLevel() {
        return 0;
    }

    @Override
    public boolean inWater() {
        return maid.isInWater();
    }

    @Override
    public boolean inRain() {
        return maid.level().isRainingAt(maid.blockPosition());
    }

    @Override
    public boolean isSwingLeftHand() {
        LivingEntity.SwingDescription swing = maid.getCurrentSwing();
        return swing != null && swing.hand() == InteractionHand.OFF_HAND;
    }

    @Override
    public float getSwingProgress() {
        return swingProgress;
    }

    @Override
    public float getHealth() {
        return maid.getHealth();
    }

    @Override
    public float getMaxHealth() {
        return maid.getMaxHealth();
    }

    @Override
    public double getArmorValue() {
        return maid.getAttributeValue(Attributes.ARMOR);
    }

    @Override
    public boolean onHurt() {
        return maid.hurtTime > 0;
    }

    @Override
    public boolean isSleep() {
        return maid.isSleeping();
    }

    @Override
    public int getFavorability() {
        return maid.getFavorability();
    }

    @Override
    public long getSeed() {
        return Math.abs(maid.getUUID().getLeastSignificantBits());
    }

    @Override
    public Biome getAtBiome() {
        return BiomeCacheUtil.getCacheBiome(maid);
    }

    @Override
    public boolean isOnGround() {
        return maid.onGround();
    }

    @Override
    @Deprecated
    public String getAtBiomeTemp() {
        float temp = BiomeCacheUtil.getCacheBiome(maid).getBaseTemperature();
        if (temp < 0.15) {
            return "COLD";
        } else if (temp < 0.55) {
            return "OCEAN";
        } else if (temp < 0.95) {
            return "MEDIUM";
        }
        return "WARM";
    }

    @Override
    @Deprecated
    public boolean hasSasimono() {
        return false;
    }

    @Override
    @Deprecated
    public boolean isHoldTrolley() {
        return false;
    }

    @Override
    @Deprecated
    public boolean isRidingMarisaBroom() {
        return false;
    }

    @Override
    @Deprecated
    public boolean isHoldVehicle() {
        return false;
    }

    @Override
    @Deprecated
    public boolean isPortableAudioPlay() {
        return false;
    }

    @Override
    @Deprecated
    public float[] getLeftHandRotation() {
        return handRotation;
    }

    @Override
    @Deprecated
    public float[] getRightHandRotation() {
        return handRotation;
    }

    @Override
    public boolean isRidingPlayer() {
        return maid.getVehicle() instanceof Player;
    }

    @Override
    @Deprecated
    public int getDim() {
        Level level = maid.level();
        return level.dimension() == Level.NETHER ? -1 : level.dimension() == Level.END ? 1 : 0;
    }
}
