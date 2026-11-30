package com.github.tartaricacid.touhoulittlemaid.entity.passive;

import com.github.tartaricacid.touhoulittlemaid.advancements.maid.TriggerType;
import com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidTamedEvent;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidTypeNameEvent;
import com.github.tartaricacid.touhoulittlemaid.data.MaidNumAttachment;
import com.github.tartaricacid.touhoulittlemaid.datagen.tag.MaidItemTags;
import com.github.tartaricacid.touhoulittlemaid.entity.info.ServerCustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.init.InitSounds;
import com.github.tartaricacid.touhoulittlemaid.init.InitTrigger;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.backpack.BaubleContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.config.MaidConfigContainer;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import com.github.tartaricacid.touhoulittlemaid.util.ParseI18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Optional;

/**
 * 无法归类的部分功能，全部放入此 Manager 里
 */
@MaidManagerDef(alias = "miscManager", exposeView = true)
public class MaidMiscManager {
    private final EntityMaid maid;

    public MaidMiscManager(EntityMaid maid) {
        this.maid = maid;
    }

    InteractionResult mobInteract(Player playerIn, InteractionHand hand) {
        // 禁止 fake player 交互女仆
        if (Platform.get().isFakePlayer(playerIn)) {
            return InteractionResult.PASS;
        }
        if (hand == InteractionHand.MAIN_HAND && maid.isOwnedBy(playerIn)) {
            ItemStack stack = playerIn.getMainHandItem();
            InteractMaidEvent event = new InteractMaidEvent(playerIn, maid, stack);
            // 利用短路原理，逐个触发对应的交互事件
            if (Platform.get().postEvent(event).isCanceled()
                || stack.interactLivingEntity(playerIn, maid, hand).consumesAction()
                || maid.openMaidGui(playerIn)) {
                return InteractionResult.SUCCESS;
            }
        } else {
            return tameMaid(playerIn.getItemInHand(hand), playerIn);
        }
        return InteractionResult.PASS;
    }

    private InteractionResult tameMaid(ItemStack stack, Player player) {
        // 普通驯服：蛋糕类物品，且女仆尚未被驯服
        boolean isNormal = !maid.isTame() && stack.is(MaidItemTags.MAID_TAMED_ITEM);
        // 主人转让：对未驯服女仆可驯服，对已驯服女仆可改换主人（NTR）
        boolean isNtr = stack.is(InitItems.OWNER_CONVERSION_TOOL.get());
        if (!(isNormal || isNtr)) {
            return InteractionResult.PASS;
        }
        // 主人女仆上限校验（结构生成的女仆也走同一条驯服路径，无需单独开绿灯）
        MaidNumAttachment cap = Platform.get().getAttachmentHelper().getData(player, InitDataAttachment.MAID_NUM);
        if (cap == null || (!cap.canAdd() && !player.isCreative())) {
            if (player instanceof ServerPlayer) {
                MutableComponent msg = Component.translatable("message.touhou_little_maid.owner_maid_num.can_not_add",
                        cap == null ? 0 : cap.get(), cap == null ? 0 : cap.getMaxNum());
                player.sendSystemMessage(msg);
            }
            return InteractionResult.PASS;
        }
        if (!maid.level().isClientSide() && player instanceof ServerPlayer) {
            boolean isNtrFlag = maid.getOwner() != null;
            if (!player.isCreative()) {
                stack.consume(1, player);
                cap.add();
            }
            maid.tame(player);
            // 清掉寻路，清掉敌对记忆
            maid.getRawNavigation().stop();
            maid.setTarget(null);
            maid.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            maid.level().broadcastEntityEvent(maid, EntityEvent.TAMING_SUCCEEDED);
            maid.playSound(InitSounds.MAID_TAMED.get(), 1.0f, 1.0f);
            if (player instanceof ServerPlayer serverPlayer) {
                InitTrigger.MAID_EVENT.get().trigger(serverPlayer, TriggerType.TAMED_MAID);
                // 结构生成的女仆才有此成就（来源判断保留）
                if (maid.getStatsManager().isStructureSpawn()) {
                    InitTrigger.MAID_EVENT.get().trigger(serverPlayer, TriggerType.TAMED_MAID_FROM_STRUCTURE);
                }
            }
            // 触发事件
            Platform.get().postEvent(new MaidTamedEvent(maid, player, isNtrFlag));
        }
        return InteractionResult.SUCCESS;
    }

    boolean openMaidGui(Player player) {
        return this.openMaidGui(player, TabIndex.MAIN);
    }

    boolean openMaidGui(Player player, int tabIndex) {
        if (!maid.isOwnedBy(player) || !maid.isAlive()) {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer && !maid.isSleeping()) {
            maid.getRawNavigation().stop();
            final int id = maid.getId();
            MenuProvider guiProvider = getGuiProvider(tabIndex);
            com.github.tartaricacid.touhoulittlemaid.platform.Platform.get().openMenu(serverPlayer, guiProvider, buffer -> buffer.writeInt(id));
        }
        return true;
    }

    private MenuProvider getGuiProvider(int tabIndex) {
        return switch (tabIndex) {
            case TabIndex.TASK_CONFIG -> maid.getTask().getTaskConfigGuiProvider(maid);
            case TabIndex.MAID_CONFIG -> MaidConfigContainer.create(maid.getId());
            case TabIndex.BAUBLE -> BaubleContainer.create(maid);
            case TabIndex.CURIOS -> {
                MenuProvider extra = com.github.tartaricacid.touhoulittlemaid.api.compat.MaidExtraGuiRegistry.find(maid);
                yield extra != null ? extra : maid.getMaidBackpackType().getGuiProvider(maid.getId());
            }
            default -> maid.getMaidBackpackType().getGuiProvider(maid.getId());
        };
    }

    void tick() {
        this.randomRestoreHealth();
        this.onMaidSleep();
    }

    private void randomRestoreHealth() {
        if (maid.getHealth() < maid.getMaxHealth() && maid.getRandom().nextFloat() < 0.0025) {
            maid.heal(1.0f);
            maid.spawnRestoreHealthParticle(maid.getRandom().nextInt(3) + 7);
        }
    }

    private void onMaidSleep() {
        if (maid.isSleeping()) {
            // 睡眠时贴床：把女仆挪到床的正上方一点点，并清除残余速度
            maid.getSleepingPos().ifPresent(pos -> maid.setPos(pos.getX() + 0.5, pos.getY() + 0.5625, pos.getZ() + 0.5));
            maid.setDeltaMovement(Vec3.ZERO);
            // 睡眠时静音，避免脚步等音效吵闹
            if (!maid.isSilent()) {
                maid.setSilent(true);
            }
        } else {
            // 下床后恢复发声
            if (maid.isSilent()) {
                maid.setSilent(false);
            }
        }
    }

    boolean shouldLeaveMountOrSitForDanger() {
        // 如果女仆和玩家骑乘同一个坐骑（如扫帚），视为安全，不下坐骑
        Entity vehicle = maid.getVehicle();
        if (vehicle != null && vehicle.getControllingPassenger() instanceof Player) {
            return false;
        }
        return true;
    }

    void sendMaidNumMessage() {
        // TODO 数值同步
    }

    Component getTypeName() {
        // 优先事件系统
        MaidTypeNameEvent typeNameEvent = new MaidTypeNameEvent(maid);
        Platform.get().postEvent(typeNameEvent);
        if (typeNameEvent.getTypeName() != null) {
            return typeNameEvent.getTypeName();
        }
        // 然后才是默认模型名
        String modelId = maid.getModelId();
        MutableComponent rawTypeName = Component.literal(maid.getType().getDescriptionId());
        Optional<com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.MaidModelInfo> info =
                ServerCustomPackLoader.SERVER_MAID_MODELS.getInfo(modelId);
        return info.map(maidModelInfo -> ParseI18n.parse(maidModelInfo.getName()))
                .orElse(rawTypeName);
    }

    @Nullable
    SpawnGroupData finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficultyIn, EntitySpawnReason reason, @Nullable SpawnGroupData spawnDataIn) {
        // 为结构生成的女仆添加特殊标签
        if (reason == EntitySpawnReason.STRUCTURE) {
            maid.getStatsManager().structureSpawn = true;
        }
        int modelSize = ServerCustomPackLoader.SERVER_MAID_MODELS.getModelSize();
        // 这里居然可能为 0
        if (modelSize > 0) {
            int skipRandom = maid.getRandom().nextInt(modelSize);
            // 与旧实现 .getModelIdSet().stream().skip(skipRandom).findFirst() 等价：
            // keySet 迭代顺序固定，手动跳过避免创建 stream 中间对象
            int index = 0;
            for (String modelId : ServerCustomPackLoader.SERVER_MAID_MODELS.getModelIdSet()) {
                if (index++ == skipRandom) {
                    maid.setModelId(modelId);
                    break;
                }
            }
        }
        return spawnDataIn;
    }

    @Nullable
    Vec3 getLegacyLeashOffset(String modelId) {
        // 牵绳挂点几何来自客户端加载的模型骨骼，服务端无此数据，
        // 经客户端钩子读取；服务端或未注册时返回 null，由 EntityMaid 回退到默认挂点。
        return com.github.tartaricacid.touhoulittlemaid.api.client.ClientHooksRegistry.get()
                .getMaidLeashOffset(modelId);
    }

    interface View {
        MaidMiscManager getMiscManager();

        default boolean openMaidGui(Player player) {
            return getMiscManager().openMaidGui(player);
        }

        default boolean openMaidGui(Player player, int tabIndex) {
            return getMiscManager().openMaidGui(player, tabIndex);
        }

        /**
         * 女仆在危险情况（比如附近有苦力怕）下是否应该停止骑乘或待命状态
         */
        default boolean shouldLeaveMountOrSitForDanger() {
            return getMiscManager().shouldLeaveMountOrSitForDanger();
        }
    }
}
