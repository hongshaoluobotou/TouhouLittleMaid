package com.github.tartaricacid.touhoulittlemaid.item;

import com.github.tartaricacid.touhoulittlemaid.compat.ysm.YsmCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.data.ProfileData;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataComponent;
import com.github.tartaricacid.touhoulittlemaid.inventory.tooltip.ItemMaidTooltip;
import com.github.tartaricacid.touhoulittlemaid.inventory.tooltip.YsmMaidInfo;
import com.github.tartaricacid.touhoulittlemaid.util.MaidItemStorageHelper;
import com.github.tartaricacid.touhoulittlemaid.util.OwnerUuidRemapper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Util;

import java.util.Optional;
import java.util.UUID;

import static net.minecraft.world.entity.Entity.TAG_CUSTOM_NAME;

public abstract class AbstractStoreMaidItem extends Item {
    private static final String MAID_OWNER = "Owner";

    public AbstractStoreMaidItem(Properties properties) {
        super(properties);
    }

    /**
     * 物品实体每 tick 更新时的处理。让掉落的手办/椅子/胶片等保持不死、发光、无敌，并在坠出世界底部时归位。
     *
     * <p>原版没有对应的可覆写方法，由加载器的实体 tick 逻辑（{@code ItemEntityStoreTickMixin}）回调本方法。
     *
     * <p>「无限寿命」的判定沿用 {@code getAge() > Short.MIN_VALUE}：物品实体刚生成的一帧 age 正好是
     * {@code Short.MIN_VALUE}，此时不应立刻置无限寿命，否则客户端与服务端时序差会偶发把刚掉落、本应正常过期的
     * 物品也锁定为不死。这是旧 bug 护栏，禁止改为无条件 {@code setUnlimitedLifetime()}。
     */
    public void onStoreItemTick(ItemStack stack, ItemEntity entity) {
        if (entity.getAge() > -32768) {
            entity.setUnlimitedLifetime();
        }
        if (!entity.isCurrentlyGlowing()) {
            entity.setGlowingTag(true);
        }
        if (!entity.isInvulnerable()) {
            entity.setPermanentlyInvulnerable(true);
        }
        Vec3 position = entity.position();
        int minY = entity.level.getMinY();
        if (position.y < minY) {
            entity.setNoGravity(true);
            entity.setDeltaMovement(Vec3.ZERO);
            entity.setPos(position.x, minY, position.z);
        }
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        CustomData maidInfo = stack.get(InitDataComponent.MAID_INFO.get());
        if (maidInfo == null) {
            return Optional.empty();
        }

        CompoundTag tag = maidInfo.copyTag();
        String modelId = ProfileData.directGetModelId(tag);
        var customName = tag.read(TAG_CUSTOM_NAME, ComponentSerialization.CODEC).orElse(null);
        // YSM 渲染相关数据
        YsmMaidInfo ysmMaidInfo = YsmCompat.getYsmMaidInfo(tag);
        return Optional.of(new ItemMaidTooltip(modelId, customName, ysmMaidInfo));
    }

    /**
     * 离线单人改昵称后，将存储物品里记录的旧 owner UUID 改写为新 UUID。
     *
     * <p>存储物品（手办 / 照片 / 胶片等）内的女仆数据复合标签中保存了 owner 的 UUID（键 {@code Owner}），
     * 以及智能石板可能携带的初始主人锁定（{@code init_maid_owner} 数据组件）。二者都依赖玩家 UUID，
     * 改名后需要随之迁移，否则 {@code spawnFromStore} 等按 owner 判定的逻辑会失败。
     *
     * @return 是否发生了改写（调用方据此决定是否回写物品栈）
     */
    public static boolean remapOwnerUuid(ItemStack stack, UUID oldUuid, UUID newUuid) {
        boolean changed = false;
        // 女仆数据复合标签内的 owner UUID
        var maidInfo = stack.get(InitDataComponent.MAID_INFO.get());
        if (maidInfo != null) {
            CompoundTag tag = maidInfo.copyTag();
            var owner = tag.read(UUIDUtil.CODEC.fieldOf(MAID_OWNER));
            if (owner.isPresent() && oldUuid.equals(owner.get())) {
                tag.store(MAID_OWNER, UUIDUtil.CODEC, newUuid);
                stack.set(InitDataComponent.MAID_INFO.get(), CustomData.of(tag));
                changed = true;
            }
        }
        // 智能石板的初始主人锁定
        if (stack.has(InitDataComponent.INIT_MAID_OWNER_TAG.get())) {
            UUID initOwner = stack.getOrDefault(InitDataComponent.INIT_MAID_OWNER_TAG.get(), Util.NIL_UUID);
            if (!initOwner.equals(Util.NIL_UUID) && oldUuid.equals(initOwner)) {
                stack.set(InitDataComponent.INIT_MAID_OWNER_TAG.get(), newUuid);
                changed = true;
            }
        }
        return changed;
    }

    /**
     * 箱子等容器里的存储物品不会经过登录期背包扫描，使用时补做可信历史身份迁移。
     * 只允许迁移给真正的单人档主；服务端判定，客户端不推测身份。
     */
    public static void remapFormerOwner(ItemStack stack, Player player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        CustomData maidInfo = stack.get(InitDataComponent.MAID_INFO.get());
        UUID owner = maidInfo == null ? null : maidInfo.copyTag().read(UUIDUtil.CODEC.fieldOf(MAID_OWNER)).orElse(null);
        if (owner != null && player.getUUID().equals(OwnerUuidRemapper.resolveFormerOwner(level.getServer(), owner))) {
            remapOwnerUuid(stack, owner, player.getUUID());
        }
        UUID initOwner = stack.get(InitDataComponent.INIT_MAID_OWNER_TAG.get());
        if (initOwner != null && player.getUUID().equals(OwnerUuidRemapper.resolveFormerOwner(level.getServer(), initOwner))) {
            remapOwnerUuid(stack, initOwner, player.getUUID());
        }
    }

    public InteractionResult spawnFromStore(UseOnContext context, Player player, Level worldIn, EntityMaid maid, Runnable runnable) {
        ItemStack stack = context.getItemInHand();
        // 释放及身份迁移由服务端负责。客户端可能仍持有箱子里保存的旧 UUID，
        // 不能在服务端有机会迁移前就以 FAIL 拦住交互。
        if (worldIn.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        remapFormerOwner(stack, player);
        CustomData compoundData = stack.get(InitDataComponent.MAID_INFO.get());
        if (compoundData == null) {
            if (!worldIn.isClientSide()) {
                MutableComponent msg = Component.translatable("message.touhou_little_maid.photo.have_no_nbt_data");
                player.sendSystemMessage(msg);
            }
            return InteractionResult.FAIL;
        }

        CompoundTag maidCompound = compoundData.copyTag();
        UUID ownerUid = maidCompound.read(UUIDUtil.CODEC.fieldOf(MAID_OWNER)).orElse(null);
        if (!player.getUUID().equals(ownerUid)) {
            MutableComponent msg = Component
                    .translatable("tooltips.touhou_little_maid.smart_slab.not_your_maid")
                    .withStyle(ChatFormatting.DARK_RED);
            if (!worldIn.isClientSide()) {
                player.sendSystemMessage(msg);
            }
            return InteractionResult.FAIL;
        }

        MaidItemStorageHelper.loadMaid(stack, maid, maidCompound);
        maid.snapTo(context.getClickedPos().above(), 0, 0);
        if (worldIn instanceof ServerLevel && !worldIn.addFreshEntity(maid)) {
            // 重复 UUID 或加载器拒绝生成时保留存储物品，避免女仆数据随消耗一起丢失。
            return InteractionResult.FAIL;
        }

        maid.spawnExplosionParticle();
        maid.playSound(SoundEvents.PLAYER_SPLASH, 1.0F, worldIn.getRandom().nextFloat() * 0.1F + 0.9F);

        runnable.run();
        return InteractionResult.SUCCESS;
    }
}
