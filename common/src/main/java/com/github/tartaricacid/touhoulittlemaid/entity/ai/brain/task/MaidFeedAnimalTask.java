package com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task;

import com.github.tartaricacid.touhoulittlemaid.advancements.maid.TriggerType;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitTrigger;
import com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil;
import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.Container;

public class MaidFeedAnimalTask extends MaidCheckRateTask {
    private static final int MAX_DELAY_TIME = 12;
    private final float speedModifier;
    private final int maxAnimalCount;
    private Animal feedEntity = null;
    private long chatBubbleKey = -1;

    public MaidFeedAnimalTask(float speedModifier, int maxAnimalCount) {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.speedModifier = speedModifier;
        this.maxAnimalCount = maxAnimalCount;
        this.setMaxCheckRate(MAX_DELAY_TIME);
    }

    @Override
    protected void start(ServerLevel worldIn, EntityMaid maid, long gameTimeIn) {
        feedEntity = null;
        Container availableInv = maid.getAvailableInv(false);
        // 单次遍历同时完成两件事：统计在家范围内的动物数量（用于 maxAnimalCount 判定），
        // 并捕获第一个可繁殖、有对应食物且能寻路到达的目标。避免对同一个实体流求值两次。
        long animalCount = 0;
        Animal firstEligible = null;
        for (Entity e : this.getEntities(maid).findAll(x ->
                maid.isWithinHome(x.blockPosition()) && x.isAlive() && x instanceof Animal)) {
            animalCount++;
            if (firstEligible == null) {
                Animal animal = (Animal) e;
                if (animal.getAge() == 0 && animal.canFallInLove()
                        && ItemsUtil.isStackIn(availableInv, animal::isFood)
                        && maid.canPathReach(animal)) {
                    firstEligible = animal;
                }
            }
        }

        if (animalCount < maxAnimalCount) {
            if (firstEligible != null) {
                feedEntity = firstEligible;
                BehaviorUtils.setWalkAndLookTargetMemories(maid, firstEligible, this.speedModifier, 0);
            }

            if (feedEntity != null && feedEntity.closerThan(maid, 2)) {
                int slot = ItemsUtil.findStackSlot(availableInv, feedEntity::isFood);
                if (slot != -1) {
                    ItemStack food = ItemsUtil.extractItem(availableInv, slot, 1, false, null);
                    if (!food.isEmpty()) {
                        maid.swingForAttack(InteractionHand.MAIN_HAND);
                        feedEntity.setInLove(null);
                        if (maid.getOwner() instanceof ServerPlayer serverPlayer) {
                            InitTrigger.MAID_EVENT.get().trigger(serverPlayer, TriggerType.MAID_FEED_ANIMAL);
                        }
                    }
                }
                feedEntity = null;
            }
        } else {
            this.chatBubbleKey = maid.getChatBubbleManager().addTextChatBubbleIfTimeout("chat_bubble.touhou_little_maid.inner.feed_animal.max_number", chatBubbleKey);
        }
    }

    private NearestVisibleLivingEntities getEntities(EntityMaid maid) {
        return maid.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty());
    }
}
