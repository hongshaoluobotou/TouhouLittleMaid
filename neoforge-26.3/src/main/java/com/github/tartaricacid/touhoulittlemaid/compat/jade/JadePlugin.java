package com.github.tartaricacid.touhoulittlemaid.compat.jade;

import com.github.tartaricacid.touhoulittlemaid.block.BlockMaidBeacon;
// 4 个纯 provider（ShrineLamp/Tombstone/Altar/PicnicMat）已上浮到 common.compat.jade.provider，
// 此处显式导入；MaidProvider 仍留在 NeoForge 专属包（引用 NeoForge 的 AddJadeInfoEvent）。
import com.github.tartaricacid.touhoulittlemaid.compat.jade.provider.AltarProvider;
import com.github.tartaricacid.touhoulittlemaid.compat.jade.provider.MaidProvider;
import com.github.tartaricacid.touhoulittlemaid.compat.jade.provider.PicnicMatProvider;
import com.github.tartaricacid.touhoulittlemaid.compat.jade.provider.ShrineLampProvider;
import com.github.tartaricacid.touhoulittlemaid.compat.jade.provider.TombstoneProvider;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityTombstone;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityAltar;
import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityPicnicMat;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class JadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(ShrineLampProvider.INSTANCE, BlockMaidBeacon.class);

        registration.registerEntityComponent(MaidProvider.INSTANCE, EntityMaid.class);

        registration.registerItemStorageClient(TombstoneProvider.INSTANCE);
        registration.registerItemStorageClient(AltarProvider.INSTANCE);
        registration.registerItemStorageClient(PicnicMatProvider.INSTANCE);
    }

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerItemStorage(TombstoneProvider.INSTANCE, EntityTombstone.class);
        registration.registerItemStorage(AltarProvider.INSTANCE, BlockEntityAltar.class);
        registration.registerItemStorage(PicnicMatProvider.INSTANCE, BlockEntityPicnicMat.class);
    }
}
