package com.github.tartaricacid.touhoulittlemaid.compat.emi;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.AbstractMaidContainerGui;
import com.github.tartaricacid.touhoulittlemaid.compat.emi.altar.EmiAltarRecipeCategory;
import com.github.tartaricacid.touhoulittlemaid.compat.emi.altar.EmiAltarRecipeMaker;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.Bounds;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * EMI 兼容入口。
 *
 * <p>NeoForge 端由 {@link EmiEntrypoint} 注解发现，Fabric 端由 {@code fabric.mod.json} 的
 * {@code emi} entrypoint 指向本类。26.3 已移除合成台/熔炉背包容器，故不再注册对应的
 * recipe handler。
 */
@EmiEntrypoint
public class MaidEmiPlugin implements EmiPlugin {
    private void registerAltarRecipeCategory(EmiRegistry registry) {
        registry.addCategory(EmiAltarRecipeCategory.ALTAR);
        registry.addWorkstation(EmiAltarRecipeCategory.ALTAR, EmiStack.of(InitItems.HAKUREI_GOHEI.get()));
        registry.addWorkstation(EmiAltarRecipeCategory.ALTAR, EmiStack.of(InitItems.SANAE_GOHEI.get()));

        EmiAltarRecipeMaker.registerAltarRecipes(registry);
    }

    /**
     * 用来隐藏过多的手办和坐垫
     */
    private void hideStacks(EmiRegistry registry) {
        List<ItemStack> groupItems = new ArrayList<>();
        groupItems.add(InitItems.GARAGE_KIT.get().getDefaultInstance());
        groupItems.add(InitItems.CHAIR.get().getDefaultInstance());

        // 先干掉所有手办和坐垫
        registry.removeEmiStacks(emiStack -> {
            ItemStack itemStack = emiStack.getItemStack();
            for (ItemStack groupItem : groupItems) {
                if (itemStack.is(groupItem.getItem()) && !ItemStack.matches(groupItem, itemStack)) {
                    return true;
                }
            }
            return false;
        });

        // 再各自添加一个回去
        for (ItemStack item : groupItems) {
            registry.addEmiStackAfter(EmiStack.of(item),
                    emiStack -> emiStack.getItemStack().is(InitItems.POWER_POINT.get()));
        }
    }

    private void registerExclusionArea(EmiRegistry registry) {
        registry.addGenericExclusionArea((screen, consumer) -> {
            if (!(screen instanceof AbstractMaidContainerGui<?> maidContainerGui)) {
                return;
            }
            for (Rect2i rect : maidContainerGui.getExclusionArea()) {
                consumer.accept(new Bounds(rect.getX(), rect.getY(), rect.getWidth(), rect.getHeight()));
            }
        });
    }

    private void registerInfoRecipe(EmiRegistry registry) {
        try {
            registry.addRecipe(getInfoRecipe(InitItems.GARAGE_KIT.get(),
                    Component.translatable("jei.touhou_little_maid.garage_kit.info")));
        } catch (RuntimeException e) {
            // EMI 的 EmiInfoRecipe 构造器会立即调用 Font.split 预计算文本行，而 EMI 的重载在
            // 自己的 worker 线程上跑。26.3 的字形烘焙要走 Renderpearl 的编码器，此时若渲染线程
            // 正在渲染加载界面（存在未关闭的 render pass），会抛
            // "Close the existing render pass before performing additional commands"。
            // 该信息页只是装饰性内容，失败时跳过它，不影响祭坛分类/排除区/折叠条目。
            TouhouLittleMaid.LOGGER.warn("Failed to register EMI info recipe, skipped", e);
        }
    }

    private EmiInfoRecipe getInfoRecipe(Item item, Component component) {
        return new EmiInfoRecipe(List.of(EmiStack.of(item)), List.of(component), null);
    }

    @Override
    public void register(EmiRegistry registry) {
        registerAltarRecipeCategory(registry);
        registerExclusionArea(registry);
        hideStacks(registry);
        // 信息页放在最后：它的注册在 26.3 上可能因字体烘焙失败而抛异常
        registerInfoRecipe(registry);
    }
}
