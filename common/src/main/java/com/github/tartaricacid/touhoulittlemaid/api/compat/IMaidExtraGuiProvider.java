package com.github.tartaricacid.touhoulittlemaid.api.compat;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.world.MenuProvider;

/**
 * 额外的女仆背包页（如 Curios 饰品页）提供者。
 *
 * <p>女仆主界面在“饰品页”标签下会依次查找已注册的提供者，第一个返回非 {@code null} 的实现生效。
 * 该接口由加载器侧的兼容模块实现并在客户端/服务端启动时注册。
 */
@FunctionalInterface
public interface IMaidExtraGuiProvider {
    /**
     * 创建额外的女仆界面
     *
     * @return 未启用或不可用时返回 {@code null}
     */
    MenuProvider create(EntityMaid maid);
}
