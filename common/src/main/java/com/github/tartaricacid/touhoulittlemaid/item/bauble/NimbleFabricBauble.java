package com.github.tartaricacid.touhoulittlemaid.item.bauble;

import com.github.tartaricacid.touhoulittlemaid.advancements.maid.TriggerType;
import com.github.tartaricacid.touhoulittlemaid.api.bauble.IMaidBauble;
import com.github.tartaricacid.touhoulittlemaid.api.event.MaidAttackEvent;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitTrigger;
import com.github.tartaricacid.touhoulittlemaid.util.ItemsUtil;
import com.github.tartaricacid.touhoulittlemaid.util.TeleportHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;

public class NimbleFabricBauble implements IMaidBauble {
    private static final int MAX_RETRY = 16;

    public NimbleFabricBauble() {
        com.github.tartaricacid.touhoulittlemaid.platform.Platform.get().registerEvent(MaidAttackEvent.class, this::onLivingDamage);
    }

    public void onLivingDamage(MaidAttackEvent event) {
        EntityMaid maid = event.getMaid();
        DamageSource source = event.getSource();
        if (!source.is(DamageTypeTags.IS_PROJECTILE)) {
            return;
        }

        int slot = ItemsUtil.getBaubleSlotInMaid(maid, this);
        if (slot < 0) {
            return;
        }
        event.setCanceled(true);

        ItemStack stack = maid.getMaidBauble().getItem(slot);
        maid.hurtAndBreak(stack, 1);
        maid.getMaidBauble().setItem(slot, stack.copyWithCount(1));

        for (int i = 0; i < MAX_RETRY; i++) {
            if (TeleportHelper.teleport(maid)) {
                if (maid.getOwner() instanceof ServerPlayer serverPlayer) {
                    InitTrigger.MAID_EVENT.get().trigger(serverPlayer, TriggerType.USE_NIMBLE_FABRIC);
                }
                return;
            }
        }
    }
}
