package com.github.tartaricacid.touhoulittlemaid.compat.carryon;

import com.github.tartaricacid.touhoulittlemaid.entity.data.ConfigData;
import com.github.tartaricacid.touhoulittlemaid.platform.attachment.AttachmentHelper;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import tschipp.carryon.common.carry.CarryOnData;
import tschipp.carryon.common.carry.CarryOnDataManager;

import javax.annotation.Nullable;
import java.util.UUID;

public final class CarryOnDataAccess {
    private CarryOnDataAccess() {
    }

    /** 只读实际搬运数据，避免为 HUD 每帧反序列化一个实体。 */
    @Nullable
    public static UUID carriedEntityId(Player player) {
        var data = carriedEntityData(player);
        return data == null ? null : data.read(Entity.TAG_UUID, UUIDUtil.CODEC).orElse(null);
    }

    /** HUD 也要遵守本次抱起时的女仆开关，包括上一次交互留下的私人气泡。 */
    @Nullable
    public static UUID visibleChatBubbleMaidId(Player player) {
        var data = carriedEntityData(player);
        if (data == null || !ConfigData.Saved.isChatBubbleShow(data, AttachmentHelper.nbtKey())) {
            return null;
        }
        return data.read(Entity.TAG_UUID, UUIDUtil.CODEC).orElse(null);
    }

    @Nullable
    private static CompoundTag carriedEntityData(Player player) {
        var carry = CarryOnDataManager.getCarryData(player);
        if (!carry.isCarrying(CarryOnData.CarryType.ENTITY)) {
            return null;
        }
        return carry.getContentNbt();
    }
}
