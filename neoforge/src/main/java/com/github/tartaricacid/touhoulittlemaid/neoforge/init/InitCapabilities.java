package com.github.tartaricacid.touhoulittlemaid.neoforge.init;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

/**
 * NeoForge 能力注册。
 *
 * <p>女仆的物品栏现在是 vanilla {@code Container}，通过 {@link VanillaContainerWrapper} 暴露为 Transfer API 的
 * {@code ResourceHandler}，以便与其它模组互通。
 */
@EventBusSubscriber(modid = TouhouLittleMaid.MOD_ID)
public final class InitCapabilities {
    private InitCapabilities() {
    }

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        // 只注册 getAllInv()：Jade 的 EntityCapability.getCapability 按注册顺序取第一个非空 provider，
        // 多注册一次 getArmorInvWrapper() 永远排在 getAllInv() 之后、永不生效（死代码），
        // 反而误导"NeoForge 行=护甲+手持"的排查。getAllInv() 已覆盖护甲+主副手+背包+饰品+隐藏+任务，
        // 与 Fabric 端 MaidItemStorageProvider.containerGroup(maid.getAllInv()) 数据源完全一致。
        event.registerEntity(Capabilities.Item.ENTITY, InitEntities.MAID.get(),
                (maid, direction) -> VanillaContainerWrapper.of(maid.getAllInv()));
    }
}
