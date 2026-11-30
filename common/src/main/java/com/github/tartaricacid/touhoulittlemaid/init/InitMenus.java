package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.inventory.container.backpack.BaubleContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.backpack.BigBackpackContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.backpack.EmptyBackpackContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.backpack.MiddleBackpackContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.backpack.SmallBackpackContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.config.MaidConfigContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.other.PicnicBasketContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.other.WirelessIOContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.task.AttackTaskConfigContainer;
import com.github.tartaricacid.touhoulittlemaid.inventory.container.task.DefaultMaidTaskConfigContainer;

import java.util.List;

/**
 * 菜单类型的提前加载。
 *
 * <p>各容器的 {@code TYPE} 是静态字段，静态初始化时才会创建（并在 Fabric 上注册）菜单类型。
 * 如果等到第一次打开界面才加载类，注册表往往已经冻结，会抛出
 * {@code Registry is already frozen}。因此需要在模组初始化阶段显式触发这些类的初始化。
 */
public final class InitMenus {
    private InitMenus() {
    }

    /**
     * 触发所有容器类的静态初始化
     */
    public static void bootstrap() {
        List<?> ignored = List.of(
                EmptyBackpackContainer.TYPE,
                SmallBackpackContainer.TYPE,
                MiddleBackpackContainer.TYPE,
                BigBackpackContainer.TYPE,
                BaubleContainer.TYPE,
                MaidConfigContainer.TYPE,
                WirelessIOContainer.TYPE,
                PicnicBasketContainer.TYPE,
                DefaultMaidTaskConfigContainer.TYPE,
                AttackTaskConfigContainer.TYPE
        );
        // 仅为触发类初始化，结果本身不需要
        ignored.size();
    }
}
