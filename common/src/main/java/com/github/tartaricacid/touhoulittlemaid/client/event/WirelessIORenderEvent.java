package com.github.tartaricacid.touhoulittlemaid.client.event;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import com.github.tartaricacid.touhoulittlemaid.item.ItemWirelessIO;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.world.WorldRenderStage;

public final class WirelessIORenderEvent {
    /**
     * 渲染无线 IO 绑定的方块位置
     */
    public static void render(WorldRenderStage stage) {
        if (stage != WorldRenderStage.AFTER_OPAQUE_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        ItemStack mainStack = mc.player.getMainHandItem();
        if (mainStack.getItem() != InitItems.WIRELESS_IO.get()) {
            return;
        }
        BlockPos pos = ItemWirelessIO.getBindingPos(mainStack);
        if (pos == null) {
            return;
        }
        Gizmos.cuboid(new AABB(pos), GizmoStyle.stroke(ARGB.colorFromFloat(1.0F, 1.0F, 0, 0)));
    }
}
