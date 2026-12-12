package com.github.tartaricacid.touhoulittlemaid.client.gui.entity.cache;

import com.github.tartaricacid.touhoulittlemaid.client.gui.block.ModelSwitcherGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.block.ModelSwitcherModelGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.model.ChairModelGui;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.model.MaidModelGui;
import com.github.tartaricacid.touhoulittlemaid.client.resource.models.SpecialMaidModelResolver;
import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.ChairModelInfo;
import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.CustomModelPack;
import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.MaidModelInfo;
import com.github.tartaricacid.touhoulittlemaid.client.util.EntityCacheUtil;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.MiscConfig;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.api.client.render.MaidRenderState;
import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityModelSwitcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#if MC<260400
import static net.minecraft.client.gui.screens.inventory.InventoryScreen.extractEntityInInventoryFollowsMouse;
//#else
import static com.github.tartaricacid.touhoulittlemaid.client.InventoryPreview.extractEntityInInventoryFollowsMouse;
//#endif
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;

import java.util.LinkedList;

import static com.github.tartaricacid.touhoulittlemaid.client.util.EntityCacheUtil.clearMaidDataResidue;

/**
 * 模型图标缓存管理器：管理待缓存队列，并在首次打开模型 GUI 时先跑一遍缓存屏幕。
 *
 * <p>缓存命中时 GUI 用静态纹理 blit 代替每帧实时渲染实体（默认模型包可达 55+ 个），
 * 从而降低模型选择界面的渲染开销。缓存只做一次（队列消费完即止）。
 */
public final class CacheIconManager {
    private static final LinkedList<MaidModelInfo> MAID_CACHE_QUEUE = new LinkedList<>();
    private static final LinkedList<ChairModelInfo> CHAIR_CACHE_QUEUE = new LinkedList<>();

    private CacheIconManager() {
    }

    public static void clearCache() {
        MAID_CACHE_QUEUE.clear();
        CHAIR_CACHE_QUEUE.clear();
    }

    public static void addMaidPack(CustomModelPack<MaidModelInfo> customModelPack) {
        MAID_CACHE_QUEUE.addAll(customModelPack.getModelList());
    }

    public static void addChairPack(CustomModelPack<ChairModelInfo> customModelPack) {
        CHAIR_CACHE_QUEUE.addAll(customModelPack.getModelList());
    }

    public static void openMaidModelGui(EntityMaid maid) {
        MaidModelGui gui = new MaidModelGui(maid);
        if (MiscConfig.MODEL_ICON_CACHE.get() && !MAID_CACHE_QUEUE.isEmpty()) {
            ScreenUtil.setScreen(new CacheScreen<>(gui, MAID_CACHE_QUEUE, CacheIconManager::renderMaid));
        } else {
            ScreenUtil.setScreen(gui);
        }
    }

    public static void openChairModelGui(EntityChair chair) {
        ChairModelGui gui = new ChairModelGui(chair);
        if (MiscConfig.MODEL_ICON_CACHE.get() && !CHAIR_CACHE_QUEUE.isEmpty()) {
            ScreenUtil.setScreen(new CacheScreen<>(gui, CHAIR_CACHE_QUEUE, CacheIconManager::renderChair));
        } else {
            ScreenUtil.setScreen(gui);
        }
    }

    public static void openModelSwitcherModelGui(EntityMaid maid, BlockEntityModelSwitcher.ModeInfo info, ModelSwitcherGui switcherGui) {
        ModelSwitcherModelGui gui = new ModelSwitcherModelGui(maid, info, switcherGui);
        if (MiscConfig.MODEL_ICON_CACHE.get() && !MAID_CACHE_QUEUE.isEmpty()) {
            ScreenUtil.setScreen(new CacheScreen<>(gui, MAID_CACHE_QUEUE, CacheIconManager::renderMaid));
        } else {
            ScreenUtil.setScreen(gui);
        }
    }

    private static void renderMaid(GuiGraphicsExtractor graphics, int posX, int posY,
                                   MaidModelInfo modelInfo, int scaleModified) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        EntityMaid maid = EntityCacheUtil.getMaid(level, EntitySpawnReason.COMMAND);
        maid.renderState = MaidRenderState.GUI;
        clearMaidDataResidue(maid, false);
        if (modelInfo.getEasterEgg() != null) {
            maid.setModelId(SpecialMaidModelResolver.EASTER_EGG_MODEL);
        } else {
            maid.setModelId(modelInfo.getModelId().toString());
        }
        maid.setIsYsmModel(false);

        int half = scaleModified / 2;
        int yOffset = scaleModified * 6 / 5;
        extractEntityInInventoryFollowsMouse(
                graphics,
                posX, posY - 3, posX + scaleModified, posY + yOffset - 3,
                (int) (half * modelInfo.getRenderItemScale()),
                0.1F,
                posX + half + 25, posY + yOffset / 2f + 15,
                maid);
    }

    private static void renderChair(GuiGraphicsExtractor graphics, int posX, int posY,
                                    ChairModelInfo modelInfo, int scaleModified) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        EntityChair chair = EntityCacheUtil.getChair(level, EntitySpawnReason.COMMAND);
        chair.setModelId(modelInfo.getModelId().toString());

        int half = scaleModified / 2;
        int yOffset = scaleModified * 3 / 2;
        extractEntityInInventoryFollowsMouse(
                graphics,
                posX, posY, posX + scaleModified, posY + yOffset,
                (int) (half * modelInfo.getRenderItemScale() * 0.9),
                0.1F,
                posX + half + 20, posY + yOffset / 2f + 10,
                chair);
    }
}
