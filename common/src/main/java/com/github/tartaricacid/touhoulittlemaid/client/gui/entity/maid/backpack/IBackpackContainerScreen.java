package com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.backpack;

import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.client.gui.widget.button.BaubleButton;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.client.gui.components.AbstractWidget;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.TabIndex;
import com.github.tartaricacid.touhoulittlemaid.network.message.OpenMaidGuiPackage;

public interface IBackpackContainerScreen {
    default BaubleButton getBaubleButton(EntityMaid maid, int leftPos, int topPos) {
        return new BaubleButton(leftPos, topPos, false, btn -> {
            OpenMaidGuiPackage message = new OpenMaidGuiPackage(maid.getId(), TabIndex.BAUBLE);
            NetworkHandler.sendToServer(message);
        });
    }

    default AbstractWidget getCuriosButton(EntityMaid maid, int leftPos, int topPos) {
        // 饰品界面按钮只在支持 Curios 的加载器上存在
        return com.github.tartaricacid.touhoulittlemaid.api.client.ClientHooksRegistry.get()
                .createCuriosButton(maid, leftPos, topPos);
    }
}
