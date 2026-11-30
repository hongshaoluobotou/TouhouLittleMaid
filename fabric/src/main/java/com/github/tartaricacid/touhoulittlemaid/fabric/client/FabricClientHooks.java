package com.github.tartaricacid.touhoulittlemaid.fabric.client;

import com.github.tartaricacid.touhoulittlemaid.api.client.IClientHooks;
import com.github.tartaricacid.touhoulittlemaid.client.gui.item.ServantBellSetScreen;
import com.github.tartaricacid.touhoulittlemaid.client.resource.loader.CustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.compat.cloth.CommonMenuIntegration;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.screens.Screen;

import java.util.Set;

/**
 * Fabric 客户端的公共代码钩子实现。
 *
 * <p>Fabric 端尚未迁移渲染与 GUI，因此这里只实现不依赖客户端 GUI 的能力；
 * 其余能力保持 {@link IClientHooks} 的默认空实现。
 */
public final class FabricClientHooks implements IClientHooks {
    @Override
    public net.minecraft.world.item.ItemStack getPatchouliBookStack() {
        if (com.github.tartaricacid.touhoulittlemaid.platform.Platform.get().isModLoaded("patchouli")) {
            return com.github.tartaricacid.touhoulittlemaid.compat.patchouli.PatchouliCompat.getBookStack(
                    com.github.tartaricacid.touhoulittlemaid.compat.patchouli.PatchouliCompat.bookId());
        }
        return net.minecraft.world.item.ItemStack.EMPTY;
    }
    @Override
    public boolean isShiftDown() {
        // 26.3 改用 SDL 输入码，这里直接用左 Shift 的按键查询
        return com.mojang.blaze3d.platform.InputConstants.isKeyDown(
                InputConstants.getKey("key.keyboard.left.shift").getValue());
    }

    @Override
    public void reloadClientPacks() {
        com.github.tartaricacid.touhoulittlemaid.client.resource.listener.CustomPackReloadListener.asyncReload();
    }

    @Override
    public Object createChairAnimatable(com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair chair) {
        return new com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoChairEntity(chair);
    }

    @Override
    public net.minecraft.network.chat.Component getGarageKitName(net.minecraft.world.item.ItemStack stack) {
        return com.github.tartaricacid.touhoulittlemaid.client.proxy.ItemGarageKitProxy.getName(stack);
    }

    @Override
    public Object createChatClientInfo(com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid maid) {
        return com.github.tartaricacid.touhoulittlemaid.client.ai.ChatClientInfos.fromMaid(maid);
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
    public void openServantBellScreen(com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid maid) {
        // 与 NeoForge 端行为一致：客户端打开仆从铃设置界面（经游戏线程 setScreen）。
        if (maid.level.isClientSide()) {
            ScreenUtil.setScreen(new ServantBellSetScreen(maid));
        }
    }

    @Override
    public void openClothConfigScreen() {
        if (com.github.tartaricacid.touhoulittlemaid.platform.Platform.get()
                .isModLoaded(com.github.tartaricacid.touhoulittlemaid.init.registry.CompatMods.CLOTH_CONFIG)) {
            // Fabric 端把 cloth 以 jar-in-jar 形式内置，理论上一定存在；直接构建共享菜单
            Screen parent = ScreenUtil.getScreen();
            me.shedaniel.clothconfig2.api.ConfigBuilder configBuilder = CommonMenuIntegration.buildConfigBuilder(null);
            configBuilder.setParentScreen(parent);
            configBuilder.setGlobalizedExpanded(true);
            ScreenUtil.setScreen(configBuilder.build());
        }
    }

    @Override
    public void openConfigScreen(Screen parent) {
        // Fabric 没有 NeoForge 的原生配置屏，统一走共享的 Cloth Config 菜单
        me.shedaniel.clothconfig2.api.ConfigBuilder configBuilder = CommonMenuIntegration.buildConfigBuilder(null);
        configBuilder.setParentScreen(parent);
        configBuilder.setGlobalizedExpanded(true);
        ScreenUtil.setScreen(configBuilder.build());
    }
}
