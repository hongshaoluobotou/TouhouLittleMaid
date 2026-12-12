package com.github.tartaricacid.touhoulittlemaid.fabric.client;

//#if MC<260400
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.backpack.*;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.config.MaidConfigContainerGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.task.AttackTaskConfigGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.task.DefaultMaidTaskConfigGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.item.PicnicBasketContainerScreen;
import com.github.tartaricacid.touhoulittlemaid.client.gui.item.WirelessIOContainerGui;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.backpack.*;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.config.MaidConfigContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.other.PicnicBasketContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.other.WirelessIOContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.task.AttackTaskConfigContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.task.DefaultMaidTaskConfigContainer;
//#else
import com.github.tartaricacid.touhoulittlemaid.client.ClientRegistrations;
//#endif

/**
 * Fabric 端的菜单界面注册。
 */
public final class FabricScreenRegistrations {
    private FabricScreenRegistrations() {
    }

    /**
     * 注册所有容器对应的界面
     */
    public static void register() {
//#if MC<260400
        net.minecraft.client.gui.screens.MenuScreens.register(EmptyBackpackContainer.TYPE, EmptyBackpackContainerScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(SmallBackpackContainer.TYPE, SmallBackpackContainerScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(MiddleBackpackContainer.TYPE, MiddleBackpackContainerScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(BigBackpackContainer.TYPE, BigBackpackContainerScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(BaubleContainer.TYPE, BaubleContainerScreen::new);

        net.minecraft.client.gui.screens.MenuScreens.register(MaidConfigContainer.TYPE, MaidConfigContainerGui::new);
        net.minecraft.client.gui.screens.MenuScreens.register(WirelessIOContainer.TYPE, WirelessIOContainerGui::new);
        net.minecraft.client.gui.screens.MenuScreens.register(PicnicBasketContainer.TYPE, PicnicBasketContainerScreen::new);

        net.minecraft.client.gui.screens.MenuScreens.register(DefaultMaidTaskConfigContainer.TYPE, DefaultMaidTaskConfigGui::new);
        net.minecraft.client.gui.screens.MenuScreens.register(AttackTaskConfigContainer.TYPE, AttackTaskConfigGui::new);
//#else
        ClientRegistrations.screens();
//#endif
    }
}
