package com.github.tartaricacid.touhoulittlemaid.client;

import com.github.tartaricacid.touhoulittlemaid.api.client.IClientHooks;
import com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoChairEntity;
import com.github.tartaricacid.touhoulittlemaid.client.proxy.ItemGarageKitProxy;
import com.github.tartaricacid.touhoulittlemaid.client.resource.loader.CustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

/**
 * NeoForge 客户端的公共代码钩子实现。
 */
public final class NeoForgeClientHooks implements IClientHooks {
    @Override
    public Object createChairAnimatable(EntityChair chair) {
        return new GeckoChairEntity(chair);
    }

    @Override
    public Component getGarageKitName(ItemStack stack) {
        return ItemGarageKitProxy.getName(stack);
    }

    @Override
    public Object createChatClientInfo(com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid maid) {
        return com.github.tartaricacid.touhoulittlemaid.client.ai.ChatClientInfos.fromMaid(maid);
    }

    @Override
    public boolean isShiftDown() {
        // 26.3 改用 SDL 输入码，这里直接用左 Shift 的 scancode 查询
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(
                com.mojang.blaze3d.platform.InputConstants.getKey("key.keyboard.left.shift").getValue());
    }

    @Override
    public void reloadClientPacks() {
        com.github.tartaricacid.touhoulittlemaid.client.resource.listener.CustomPackReloadListener.asyncReload();
    }

    @Override
    public Object createChatBubbleRenderer(
            com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleData data, Object position) {
        return com.github.tartaricacid.touhoulittlemaid.client.chatbubble.ChatBubbleRendererFactory.create(
                data, (com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleRenderer.Position) position);
    }

    @Override
    public Set<String> getChairModelIds() {
        return CustomPackLoader.CHAIR_MODELS.getModelIdSet();
    }

    @Override
    public float getChairMountedYOffset(String modelId) {
        return CustomPackLoader.CHAIR_MODELS.getModelMountedYOffset(modelId);
    }

    @Override
    public boolean isChairRideable(String modelId) {
        return CustomPackLoader.CHAIR_MODELS.getModelTameableCanRide(modelId);
    }

    @Override
    public boolean isChairNoGravity(String modelId) {
        return CustomPackLoader.CHAIR_MODELS.getModelNoGravity(modelId);
    }

    @Override
    public String getChairModelName(String modelId) {
        return CustomPackLoader.CHAIR_MODELS.getInfo(modelId).map(info -> info.getName()).orElse(null);
    }

    @Override
    public void openServantBellScreen(com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid maid) {
        com.github.tartaricacid.touhoulittlemaid.client.proxy.ItemServantBellProxy.openServantBellSetScreen(maid);
    }

    @Override
    public Set<String> getMaidModelIds() {
        return CustomPackLoader.MAID_MODELS.getModelIdSet();
    }

    @Override
    @javax.annotation.Nullable
    public net.minecraft.world.phys.Vec3 getMaidLeashOffset(String modelId) {
        var modelOptional = CustomPackLoader.MAID_MODELS.getModel(modelId);
        var infoOptional = CustomPackLoader.MAID_MODELS.getInfo(modelId);
        if (modelOptional.isEmpty() || infoOptional.isEmpty()) {
            return null;
        }
        var model = modelOptional.get();
        float renderEntityScale = infoOptional.get().getRenderEntityScale();

        // 优先使用手臂定位骨骼（牵绳通常挂在手腕/手肘位置），其次退回头部
        com.github.tartaricacid.simplebedrockmodel.client.bedrock.model.BedrockPart arm = null;
        net.minecraft.world.entity.HumanoidArm armSide = net.minecraft.world.entity.HumanoidArm.RIGHT;
        if (model.hasRightArm()) {
            arm = model.getRightArm();
        } else if (model.hasLeftArm()) {
            arm = model.getLeftArm();
            armSide = net.minecraft.world.entity.HumanoidArm.LEFT;
        }

        if (arm != null) {
            var positioningModel = model.getArmPositioningModel(armSide);
            float posX = positioningModel != null ? positioningModel.x : 0;
            float posY = positioningModel != null ? positioningModel.y : 0;
            float posZ = positioningModel != null ? positioningModel.z : 0;
            // 手臂骨骼自身坐标（单位：模型像素，/16 转成方块单位）
            float armX = arm.x / 16.0F;
            float armY = arm.y / 16.0F;
            float armZ = arm.z / 16.0F;
            float poseX = armX + posX;
            float poseY = posY + 0.5F + armY;
            float poseZ = armZ + posZ;
            return new net.minecraft.world.phys.Vec3(
                    poseX * renderEntityScale, (1.5 - poseY) * renderEntityScale, poseZ * renderEntityScale);
        }

        if (model.hasHead()) {
            var head = model.getHead();
            return new net.minecraft.world.phys.Vec3(
                    head.x / 16.0F * renderEntityScale,
                    (1.5 - head.y / 16.0F) * renderEntityScale,
                    head.z / 16.0F * renderEntityScale);
        }
        return null;
    }

    @Override
    public net.minecraft.client.gui.components.AbstractWidget createCuriosButton(
            com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid maid, int leftPos, int topPos) {
        return com.github.tartaricacid.touhoulittlemaid.compat.curios.client.CuriosCompatClient.createCuriosButton(maid)
                .apply(leftPos, topPos);
    }

    @Override
    public boolean isCuriosScreenAvailable() {
        return com.github.tartaricacid.touhoulittlemaid.compat.curios.CuriosCompat.isLoadedOrEnable();
    }

    @Override
    public boolean openCuriosScreen(com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid maid) {
        return false;
    }

    @Override
    public void curiosUpdatePage(int page) {
        com.github.tartaricacid.touhoulittlemaid.compat.curios.client.CuriosCompatClient.clientUpdatePage(page);
    }

    @Override
    public void openClothConfigScreen() {
        if (com.github.tartaricacid.touhoulittlemaid.platform.Platform.get()
                .isModLoaded(com.github.tartaricacid.touhoulittlemaid.init.registry.CompatMods.CLOTH_CONFIG)) {
            com.github.tartaricacid.touhoulittlemaid.compat.cloth.ClothConfigCompat.openConfigScreen();
        }
    }

    @Override
    public void openConfigScreen(net.minecraft.client.gui.screens.Screen parent) {
        net.neoforged.fml.ModList.get().getModContainerById(
                com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid.MOD_ID).ifPresent(container -> {
            if (parent != null) {
                com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil.setScreen(
                        new net.neoforged.neoforge.client.gui.ConfigurationScreen(container, parent));
            }
        });
    }

    @Override
    public net.minecraft.world.item.ItemStack getPatchouliBookStack() {
        if (com.github.tartaricacid.touhoulittlemaid.platform.Platform.get()
                .isModLoaded(com.github.tartaricacid.touhoulittlemaid.init.registry.CompatMods.PATCHOULI)) {
            return com.github.tartaricacid.touhoulittlemaid.compat.patchouli.PatchouliCompat
                    .getBookStack(com.github.tartaricacid.touhoulittlemaid.compat.patchouli.PatchouliCompat.bookId());
        }
        return net.minecraft.world.item.ItemStack.EMPTY;
    }
}
