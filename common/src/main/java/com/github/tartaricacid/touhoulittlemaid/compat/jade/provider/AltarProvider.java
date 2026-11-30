package com.github.tartaricacid.touhoulittlemaid.compat.jade.provider;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityAltar;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.Accessor;
import snownee.jade.api.view.*;

import java.util.Collections;
import java.util.List;

// 物品存储扩展：祭坛方块实体中存储的物品。
// 双端通用（仅依赖 common TLM 类与 Jade API），上浮 common；由各加载器 JadePlugin 注册。
public enum AltarProvider implements IServerExtensionProvider<ItemStack>, IClientExtensionProvider<ItemStack, ItemView> {

    INSTANCE;

    private static final Identifier UID = IdentifierUtil.modLoc("altar");

    @Override
    public List<ClientViewGroup<ItemView>> getClientGroups(Accessor<?> accessor, List<ViewGroup<ItemStack>> list) {
        return ClientViewGroup.map(list, ItemView::new, null);
    }

    @Override
    public @Nullable List<ViewGroup<ItemStack>> getGroups(Accessor<?> accessor) {
        if (accessor.getTarget() instanceof BlockEntityAltar altar) {
            ItemStack storageItem = altar.getStorageItem();
            if (!storageItem.isEmpty()) {
                return List.of(new ViewGroup<>(Collections.singletonList(storageItem.copy())));
            }
        }
        return null;
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
