package com.github.tartaricacid.touhoulittlemaid.fabric.compat.jade.provider;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.Accessor;
import snownee.jade.api.view.ClientViewGroup;
import snownee.jade.api.view.IServerExtensionProvider;
import snownee.jade.api.view.IClientExtensionProvider;
import snownee.jade.api.view.ItemView;
import snownee.jade.api.view.ViewGroup;
import snownee.jade.util.CommonProxy;

import java.util.List;

/**
 * 女仆物品栏（装备行）暴露给 Jade 的 Fabric 端 provider。
 *
 * <p>NeoForge 端靠 {@code InitCapabilities} 把女仆背包注册为 {@code Capabilities.Item.ENTITY}，
 * Jade 的 {@code CommonProxy.findItemHandler} 经该能力拿到 {@code VanillaContainerWrapper.of(maid.getAllInv())}，
 * 从而在服务端下发的 {@code serverData} 里带出 {@code minecraft:item_storage} 键，tooltip 显示装备行。
 *
 * <p>Fabric 端 Jade 的 {@code findItemHandler} 只处理 {@code BlockAccessor}（{@code ItemStorage.SIDED} 是
 * {@code BlockApiLookup}，没有实体维度的 storage 查询），且 {@code findContainer} 仅认 {@code instanceof Container}，
 * 而 {@code EntityMaid} 不是 {@code Container}——所以 Fabric 侧的女仆物品栏永远不会被自动检出。
 *
 * <p>因此这里走与 {@code TombstoneProvider} 完全同构的注册路径：实现 {@code IServerExtensionProvider}，
 * 在 {@link #getGroups(Accessor)} 里把女仆的全部物品栏（{@code getAllInv()}，对齐 NeoForge 端
 * {@code VanillaContainerWrapper.of(maid.getAllInv())} 的槽位语义）喂给 {@code CommonProxy.containerGroup}，
 * 由 Jade 统一的 {@code ItemStorageProvider} 写入 {@code minecraft:item_storage} 键。
 * 这样 Fabric 端 tooltip 出现装备行，与 NeoForge 端行为对齐。
 *
 * <p>本类仅经 Jade 插件链加载（仅在 Jade 在场时触达），不引用任何 Jade 之外的第三方类，软依赖红线不受影响。
 */
public enum MaidItemStorageProvider implements IServerExtensionProvider<ItemStack>, IClientExtensionProvider<ItemStack, ItemView> {
    INSTANCE;

    private static final Identifier UID = IdentifierUtil.modLoc("maid_item_storage");

    @Override
    public @Nullable List<ViewGroup<ItemStack>> getGroups(Accessor<?> accessor) {
        if (accessor.getTarget() instanceof EntityMaid maid) {
            // getAllInv() 返回组合 Container（护甲+主副手+背包+饰品+隐藏+任务），对齐 NeoForge 端暴露的容器视图。
            Container allInv = maid.getAllInv();
            // 必须用 3 参重载显式传 finder：2 参重载内部的 finder 是 CommonProxy::findContainer
            // （BootstrapMethods 实证），即"从 accessor 自动检出容器"——EntityMaid 不是 Container，
            // findContainer 恒返 null → ItemCollector.update 返 null → item_storage 整键消失。
            // 传入的 container 仅作 ItemCollector 缓存 key，产数走 finder.apply(accessor)，
            // 故 finder 必须显式返回我们的组合容器。合并/分页语义与 NeoForge 端 storageGroup 同源。
            return CommonProxy.containerGroup(allInv, accessor, a -> allInv);
        }
        return null;
    }

    @Override
    public List<ClientViewGroup<ItemView>> getClientGroups(Accessor<?> accessor, List<ViewGroup<ItemStack>> list) {
        return ClientViewGroup.map(list, ItemView::new, null);
    }

    @Override
    public Identifier getUid() {
        return UID;
    }
}
