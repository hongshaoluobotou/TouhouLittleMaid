package com.github.tartaricacid.touhoulittlemaid.item;

import com.github.tartaricacid.touhoulittlemaid.compat.ysm.YsmCompat;
import com.github.tartaricacid.touhoulittlemaid.entity.data.ProfileData;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataComponent;
import com.github.tartaricacid.touhoulittlemaid.inventory.tooltip.YsmMaidInfo;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.apache.commons.lang3.StringUtils;

import static com.github.tartaricacid.touhoulittlemaid.init.InitDataComponent.ENTITY_ID_TAG_NAME;

public class ItemGarageKit extends BlockItem {
    public static final String DEFAULT_MODEL_ID = "touhou_little_maid:hakurei_reimu";
    public static final CustomData DEFAULT_DATA = getDefaultData();

    public ItemGarageKit(Identifier id) {
        super(InitBlocks.GARAGE_KIT.get(), new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, id))
                .stacksTo(1));
    }

    public static CustomData getMaidData(ItemStack stack) {
        return stack.getOrDefault(InitDataComponent.MAID_INFO.get(), DEFAULT_DATA);
    }

    private static CustomData getDefaultData() {
        CompoundTag data = new CompoundTag();
        data.putString(ENTITY_ID_TAG_NAME, EntityMaid.ENTITY_ID.toString());
        ProfileData.directSetModelId(data, DEFAULT_MODEL_ID);
        // 默认数据需要强制指定 YSM 渲染为空
        data.putBoolean(EntityMaid.IS_YSM_MODEL_TAG, false);
        return CustomData.of(data);
    }

    @Override
    public Component getName(ItemStack stack) {
        // 仅在客户端查询本地化后的手办名称，否则回落到默认物品名
        if (com.github.tartaricacid.touhoulittlemaid.platform.EnvHelper.isClient()) {
            // 优先使用 YSM 模型名称
            YsmMaidInfo ysmMaidInfo = YsmCompat.getYsmMaidInfo(getMaidData(stack).copyTag());
            if (YsmCompat.isInstalled() && ysmMaidInfo.isYsmModel()) {
                MutableComponent prefix = Component.translatable("block.touhou_little_maid.garage_kit.prefix");
                String name = ysmMaidInfo.name();
                if (StringUtils.isNotBlank(name)) {
                    try {
                        Component ysmName = ComponentSerialization.CODEC
                                .parse(JsonOps.INSTANCE, JsonParser.parseString(name))
                                .result()
                                .orElse(Component.literal(ysmMaidInfo.modelId()));
                        return prefix.append(ysmName);
                    } catch (Exception e) {
                        return prefix.append(Component.literal(ysmMaidInfo.modelId()));
                    }
                }
                return prefix.append(Component.literal(ysmMaidInfo.modelId()));
            }

            // 然后才是默认模型名（由客户端代理解析）
            Component name = com.github.tartaricacid.touhoulittlemaid.api.client.ClientHooksRegistry.get().getGarageKitName(stack);
            if (name != null) {
                return name;
            }
        }
        return super.getName(stack);
    }
}
