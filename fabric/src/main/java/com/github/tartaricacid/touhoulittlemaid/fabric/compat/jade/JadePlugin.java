package com.github.tartaricacid.touhoulittlemaid.fabric.compat.jade;

import com.github.tartaricacid.touhoulittlemaid.block.BlockMaidBeacon;
import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityAltar;
import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityPicnicMat;
import com.github.tartaricacid.touhoulittlemaid.compat.jade.provider.AltarProvider;
import com.github.tartaricacid.touhoulittlemaid.compat.jade.provider.PicnicMatProvider;
import com.github.tartaricacid.touhoulittlemaid.compat.jade.provider.ShrineLampProvider;
import com.github.tartaricacid.touhoulittlemaid.compat.jade.provider.TombstoneProvider;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityTombstone;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
// 女仆 provider 留在 Fabric 专属包：它引用 Fabric 专属的 AddJadeInfoEvent 扩展事件。
import com.github.tartaricacid.touhoulittlemaid.fabric.compat.jade.provider.MaidItemStorageProvider;
import com.github.tartaricacid.touhoulittlemaid.fabric.compat.jade.provider.MaidProvider;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

// Fabric 端 Jade 插件入口。Jade 在 Fabric 上通过 fabric.mod.json 的 entrypoints."jade" 懒查询此类，
// Jade 未安装时 Fabric Loader 永不加载本类（天然软依赖，不触发任何 snownee.jade.* 类加载）。
// 插件 id 由 Jade 按本类的归属 mod（touhou_little_maid）推断，故与 NeoForge 端一致，
// 配置翻译键 config.jade.plugin_touhou_little_maid.* 双端共享、不断裂。
@WailaPlugin
public class JadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(ShrineLampProvider.INSTANCE, BlockMaidBeacon.class);

        registration.registerEntityComponent(MaidProvider.INSTANCE, EntityMaid.class);

        registration.registerItemStorageClient(TombstoneProvider.INSTANCE);
        registration.registerItemStorageClient(AltarProvider.INSTANCE);
        registration.registerItemStorageClient(PicnicMatProvider.INSTANCE);
        // 与下方 register(...) 里的 registerItemStorage(MaidItemStorageProvider, EntityMaid) 配对：
        // 服务端 getGroups 把 maid.getAllInv() 写入 item_storage 键时用的 UID 是 MaidItemStorageProvider 的，
        // 客户端 mapToClientGroups 必须能按这个 UID 在客户端 itemStorageProviders 里查到对应 provider 才能渲染。
        // 漏注册客户端会导致整个女仆装备行在 Fabric 端不显示（与 TombstoneProvider 的注册方式保持一致）。
        registration.registerItemStorageClient(MaidItemStorageProvider.INSTANCE);
    }

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerItemStorage(TombstoneProvider.INSTANCE, EntityTombstone.class);
        registration.registerItemStorage(AltarProvider.INSTANCE, BlockEntityAltar.class);
        registration.registerItemStorage(PicnicMatProvider.INSTANCE, BlockEntityPicnicMat.class);
        // 女仆物品栏（装备行）：Fabric 端 Jade 不读实体 Transfer storage，故同 Tombstone 走自定义
        // IServerExtensionProvider，把 maid.getAllInv() 喂给 Jade，对齐 NeoForge 端 capability 暴露行为。
        registration.registerItemStorage(MaidItemStorageProvider.INSTANCE, EntityMaid.class);
    }
}
