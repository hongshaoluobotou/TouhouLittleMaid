package com.github.tartaricacid.touhoulittlemaid.compat.jade.provider;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityTombstone;
import com.google.common.collect.Lists;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.Accessor;
import snownee.jade.api.view.*;

import java.util.List;

// 物品存储扩展：墓碑实体中存储的物品列表。
// 双端通用（仅依赖 common TLM 类与 Jade API），上浮 common；由各加载器 JadePlugin 注册。
public enum TombstoneProvider implements IServerExtensionProvider<ItemStack>, IClientExtensionProvider<ItemStack, ItemView> {

    INSTANCE;

    private static final Identifier UID = IdentifierUtil.modLoc("tombstone");

    @Override
    public List<ClientViewGroup<ItemView>> getClientGroups(Accessor<?> accessor, List<ViewGroup<ItemStack>> list) {
        return ClientViewGroup.map(list, ItemView::new, null);
    }

    @Override
    public @Nullable List<ViewGroup<ItemStack>> getGroups(Accessor<?> accessor) {
        if (accessor.getTarget() instanceof EntityTombstone tombstone) {
            List<ItemStack> list = Lists.newArrayList();
            var items = tombstone.getItems();
            for (int i = 0; i < items.getContainerSize(); i++) {
                ItemStack stack = items.getItem(i);
                if (stack.isEmpty()) {
                    continue;
                }
                list.add(stack.copy());
            }
            return List.of(new ViewGroup<>(list));
        }
        return null;
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
