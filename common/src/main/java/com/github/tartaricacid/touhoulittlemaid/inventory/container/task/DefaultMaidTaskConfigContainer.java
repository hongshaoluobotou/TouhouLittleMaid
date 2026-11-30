package com.github.tartaricacid.touhoulittlemaid.inventory.container.task;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class DefaultMaidTaskConfigContainer extends TaskConfigContainer {
    public static final MenuType<DefaultMaidTaskConfigContainer> TYPE = Platform.get().createMenuType("default_maid_task_config_container", 
            (windowId, inv, data) -> new DefaultMaidTaskConfigContainer(windowId, inv, data.readInt()));

    public DefaultMaidTaskConfigContainer(int id, Inventory inventory, int entityId) {
        super(TYPE, id, inventory, entityId);
    }
}
