package com.github.tartaricacid.touhoulittlemaid.client.gui.entity.model;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.github.tartaricacid.touhoulittlemaid.client.gui.widget.button.ImageButtonWithId;
import com.github.tartaricacid.touhoulittlemaid.client.gui.widget.button.TouhouImageButton;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.texture.SizeTexture;
import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.CustomModelPack;
import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.IModelInfo;
import com.github.tartaricacid.touhoulittlemaid.util.GuiTools;
import com.github.tartaricacid.touhoulittlemaid.util.ParseI18n;
import com.google.common.collect.Lists;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//#if MC<260400
import net.minecraft.client.renderer.texture.SimpleTexture;
//#endif
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.NonNull;

import java.util.*;

import static com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.MaidModelInfo.ENCRYPT_EGG_NAME;
import static com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.MaidModelInfo.NORMAL_EGG_NAME;

public abstract class AbstractModelGui<T extends LivingEntity, E extends IModelInfo> extends Screen {
    public static final Button.OnPress NO_PRESS = (b) -> {
    };

    private static final Identifier BG = IdentifierUtil.modLoc("textures/gui/skin_select.png");
    private static final Identifier SIDE = IdentifierUtil.modLoc("textures/gui/skin_select_side.png");
    private static final Identifier EMPTY_ICON = IdentifierUtil.modLoc("textures/gui/empty_model_pack_icon.png");

//#if MC<260400
    private static final SimpleTexture EMPTY_ICON_TEXTURE = new SimpleTexture(EMPTY_ICON);
//#endif

    // 模型网格布局：每页 11 列 x 5 行，共 55 个
    private static final int GRID_COLUMNS = 11;
    private static final int GRID_ROWS = 5;
    private static final int PER_PAGE = GRID_COLUMNS * GRID_ROWS;

    protected final T entity;
    private final SkinGuiNumber<E> guiNumber;
    private final List<CustomModelPack<E>> modelPackList;

    private EditBox searchBox;
    private String searchText = "";
    // 搜索模式下过滤后的模型列表；仅在搜索文本/模式变化时重算（见 updateFilteredModelList）
    private List<E> filteredModelList = null;
    // 是否处于搜索模式
    private boolean isSearchMode = false;
    // 所有 pack 中的模型列表（构造时一次性汇总，搜索时为过滤源）
    private List<E> allModelsList = null;
    // 是否正在拖拽滚动条
    private boolean scrolling = false;

    public AbstractModelGui(T entity, List<CustomModelPack<E>> listPack) {
        super(Component.literal("Custom Model GUI"));
        this.entity = entity;
        this.modelPackList = listPack;
        this.guiNumber = new SkinGuiNumber<>(modelPackList);

        setPageIndex(Math.clamp(getPageIndex(), 0, guiNumber.getPageSize() - 1));
        setPackIndex(Math.clamp(getPackIndex(), 0, guiNumber.getPackSize() - 1));
        setRowIndex(Math.clamp(getRowIndex(), 0, guiNumber.getRowSize(getPackIndex())));

        // 初始化所有模型列表（仅初始化一次）
        this.allModelsList = Lists.newArrayList();
        for (CustomModelPack<E> pack : modelPackList) {
            allModelsList.addAll(pack.getModelList());
        }
    }

    /**
     * 绘制左侧示例实体
     *
     * @param middleX 屏幕参考中点
     * @param middleY 屏幕参考中点
     * @param mouseX  鼠标 x 坐标
     * @param mouseY  鼠标 Y 坐标
     */
    protected abstract void drawLeftEntity(GuiGraphicsExtractor graphics, int middleX, int middleY, float mouseX, float mouseY);

    /**
     * 绘制右侧示例实体
     *
     * @param posX      实体所在的 x 坐标
     * @param posY      实体所在的 y 坐标
     * @param modelItem 该实体应该对应的模型数据
     */
    protected abstract void drawRightEntity(GuiGraphicsExtractor graphics, int posX, int posY, E modelItem);

    /**
     * 打开详情界面
     *
     * @param entity    实体
     * @param modelInfo 该实体应该对应的模型数据
     */
    protected abstract void openDetailsGui(T entity, E modelInfo);

    /**
     * 发包通知模型更改
     *
     * @param entity    实体
     * @param modelInfo 该实体应该对应的模型数据
     */
    protected abstract void notifyModelChange(T entity, E modelInfo);

    protected abstract void addModelCustomTips(E modelItem, List<Component> tooltips);

    protected abstract int getPackIndex();

    protected abstract void setPackIndex(int packIndex);

    protected abstract int getRowIndex();

    protected abstract void setRowIndex(int rowIndex);

    protected abstract int getPageIndex();

    protected abstract void setPageIndex(int packIndex);

    @Override
    public void init() {
        // 清除按钮列表、标签列表，用于重载按键
        this.clearWidgets();

        // 搜索模式下基于当前 searchText 重建过滤列表（仅在搜索模式/文本变化时随 init 重算，不在每帧触发）
        this.updateFilteredModelList();

        int startX = this.width / 2 + 50;
        int startY = this.height / 2;

        // 模型包的分栏按钮
        for (int index = 0; index < 7; index++) {
            addTabButton(startX, startY, index);
        }

        // 关闭当前界面的按键
        this.addRenderableWidget(new TouhouImageButton(startX + 122, startY - 97, 21, 17,
                58, 201, 18, BG, b -> this.onClickCloseButton()));

        // 添加切换页面的按钮
        addPageButton(startX, startY);

        // 添加切换模型的按钮
        addModelButton(startX, startY);

        // 模型包翻页
        addScrollButton(startX, startY);

        // 创建搜索框（始终创建，根据模式控制可见性）
        int searchBoxWidth = 216;
        int searchBoxX = startX - 96;
        int searchBoxY = startY + 101;

        this.searchBox = new EditBox(this.font, searchBoxX, searchBoxY, searchBoxWidth, 18,
                Component.translatable("gui.touhou_little_maid.skin.search"));
        this.searchBox.setMaxLength(48);
        this.searchBox.setBordered(true);
        this.searchBox.setTextColor(0xFFFFFFFF);
        this.searchBox.setValue(searchText);
        this.searchBox.setHint(Component.translatable("gui.touhou_little_maid.skin.search.hint")
                .withStyle(ChatFormatting.DARK_GRAY));
        this.searchBox.setResponder(this::onSearchTextChanged);

        // 根据搜索模式设置可见性
        this.searchBox.setVisible(isSearchMode);
        this.addRenderableWidget(this.searchBox);

        // 添加搜索标签（独立的标签，位于左下角）
        this.addSearchTabButton(startX, startY);
    }

    private void addModelButton(int startX, int startY) {
        // 使用过滤后的列表
        List<E> displayList = getDisplayModelList();
        int fromIndex = guiNumber.modelFromIndex(getRowIndex());
        if (fromIndex >= displayList.size()) {
            return;
        }
        int toIndex = Math.min(fromIndex + GRID_COLUMNS * GRID_ROWS, displayList.size());

        // 开始添加按键，按键中心相对网格原点的偏移由 ModelGrid 计算
        ModelGrid grid = new ModelGrid(startX, startY);
        for (E modelItem : displayList.subList(fromIndex, toIndex)) {
            int[] pos = grid.next();
            this.addRenderableWidget(new TouhouImageButton(pos[0] - 8, pos[1] - 26, 15,
                    24, 41, 201, 24, BG, onModelButtonClick(modelItem)));
        }
    }

    private void addScrollButton(int startX, int startY) {
        TouhouImageButton upButton = new TouhouImageButton(startX - 256 / 2 + 253, startY - 73, 14,
                10, 24, 15, 10, SIDE, b -> {
            int row = Math.clamp(getRowIndex() - 1, 0, getDisplayRowSize());
            if (row != getRowIndex()) {
                setRowIndex(row);
                this.init();
            }
        });
        Button downButton = new TouhouImageButton(startX - 256 / 2 + 253, startY - 73 + 156, 14,
                10, 38, 15, 10, SIDE, b -> {
            int row = Math.clamp(getRowIndex() + 1, 0, getDisplayRowSize());
            if (row != getRowIndex()) {
                setRowIndex(row);
                this.init();
            }
        });
        this.addRenderableWidget(upButton);
        this.addRenderableWidget(downButton);
    }

    private Button.OnPress onModelButtonClick(E modelItem) {
        return (button) -> {
            if (net.minecraft.client.Minecraft.getInstance().hasShiftDown()) {
                openDetailsGui(entity, modelItem);
            } else {
                notifyModelChange(entity, modelItem);
            }
        };
    }

    private void addPageButton(int startX, int startY) {
        Button prePage = Button.builder(Component.literal("<"), b -> {
            setRowIndex(0);
            setPageIndex(Math.clamp(getPageIndex() - 1, 0, guiNumber.getPageSize() - 1));
            setPackIndex(guiNumber.tabToPackIndex(0, getPageIndex()));
            this.init();
        }).pos(startX - 119, startY - 101).size(20, 20).build();
        Button nextPage = Button.builder(Component.literal(">"), b -> {
            setRowIndex(0);
            setPageIndex(Math.clamp(getPageIndex() + 1, 0, guiNumber.getPageSize() - 1));
            setPackIndex(guiNumber.tabToPackIndex(0, getPageIndex()));
            this.init();
        }).pos(startX + 99, startY - 101).size(20, 20).build();
        if (getPageIndex() == 0) {
            prePage.active = false;
        }
        if (getPageIndex() == guiNumber.getPageSize() - 1) {
            nextPage.active = false;
        }
        this.addRenderableWidget(prePage);
        this.addRenderableWidget(nextPage);
    }

    private void addTabButton(int startX, int startY, int index) {
        // 当前选中标签
        if (index == guiNumber.getTabIndex(getPackIndex()) && !isSearchMode) {
            // 当前选中的标签（选中状态）
            this.addRenderableWidget(new TouhouImageButton(startX - 98 + 28 * index, startY - 108,
                    28, 31, 116, 224, 0, BG, NO_PRESS));
            return;
        }

        // 其他标签
        if (index < guiNumber.getTabSize(getPackIndex())) {
            this.addRenderableWidget(new ImageButtonWithId(index, startX - 98 + 28 * index, startY - 105,
                    28, 25, 116, 194, 0, BG, b -> {
                ImageButtonWithId imageButton = (ImageButtonWithId) b;
                int packIndex = guiNumber.tabToPackIndex(imageButton.getIndex(), getPageIndex());
                setRowIndex(0);
                setPackIndex(packIndex);

                // 当点击其他标签页时，清空搜索状态
                isSearchMode = false;
                searchText = "";
                this.init();
            }));
        }
    }

    /**
     * 添加搜索标签按钮（独立的标签，位于左下角）
     */
    private void addSearchTabButton(int startX, int startY) {
        // 搜索标签位置：右侧UI的左下角
        int searchTabX = startX - 121;
        int searchTabY = startY + 100;

        if (isSearchMode) {
            this.addRenderableWidget(new TouhouImageButton(searchTabX, searchTabY - 4, 24, 26,
                    145, 194, 0, BG, NO_PRESS));
        } else {
            this.addRenderableWidget(new TouhouImageButton(searchTabX, searchTabY, 24, 21,
                    145, 220, 0, BG, b -> {
                // 切换到搜索模式
                setRowIndex(0);
                isSearchMode = true;
                this.init();
            }));
        }
    }

    @Override
//#if MC<260400
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
//#else
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        float partialTicks = graphics.partialTicks();
//#endif
//#if MC<260400
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
//#else
        super.extractRenderState(graphics);
//#endif
        // 中心点
        int middleX = this.width / 2 + 50;
        int middleY = this.height / 2;

        // 绘制 GUI 背景
        GuiTools.guiBlit(graphics, BG, middleX - 256 / 2, middleY - 80, 0, 0, 256, 180);
        GuiTools.guiBlit(graphics, SIDE, middleX - 256 / 2 + 250, middleY - 80, 0, 0, 24, 180);

        // 绘制侧边的滚动条
        drawScrollSide(graphics, middleX, middleY);

        // 调用父类方法绘制按钮列表、标签列表
        drawButton(graphics, mouseX, mouseY, partialTicks);

        // 绘制标签栏图标
        drawTabIcon(graphics, middleX, middleY);

        // 绘制左边示例实体
        drawLeftEntity(graphics, middleX, middleY, mouseX, mouseY);

        // 绘制实体，绘制完毕后绘制文本提示
        drawEntity(graphics, middleX, middleY);

        // 绘制其他文本提示
        drawTooltips(graphics, mouseX, mouseY, middleX, middleY);
    }

    private void drawButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        for (Renderable button : this.renderables) {
//#if MC<260400
            button.extractRenderState(graphics, mouseX, mouseY, partialTicks);
//#else
            button.extractRenderState(graphics);
//#endif
        }
    }

    private void drawScrollSide(GuiGraphicsExtractor graphics, int middleX, int middleY) {
        if (canScrollCurrentList()) {
            GuiTools.guiBlit(graphics, SIDE, middleX - 256 / 2 + 254,
                    (middleY - 61) + (int) (127 * getCurrentScrollPosition()),
                    24, 0, 12, 15);
        } else {
            GuiTools.guiBlit(graphics, SIDE, middleX - 256 / 2 + 254,
                    middleY - 61 + (int) (127 * getCurrentScrollPosition()),
                    36, 0, 12, 15);
        }
    }

    private void drawTabIcon(GuiGraphicsExtractor graphics, int middleX, int middleY) {
        // 模型包的分栏按钮图标
        int size = guiNumber.getTabSize(getPackIndex());
        for (int index = 0; index < size; index++) {
            CustomModelPack<E> pack = modelPackList.get(guiNumber.tabToPackIndex(index, getPageIndex()));
            Identifier icon = pack.getIcon();
            if (icon == null) {
                continue;
            }

            int x = middleX - 92 + 28 * index;
            int y = middleY - 98;
            if (isMissingPackIcon(icon)) {
                GuiTools.guiBlit(graphics, EMPTY_ICON, x, y, 0, 0, 16, 16, 16, 16);
                continue;
            }
            if (pack.getIconAnimation() == CustomModelPack.AnimationState.UNCHECK) {
                checkIconAnimation(pack, icon);
            }
            if (pack.getIconAnimation() == CustomModelPack.AnimationState.FALSE) {
                GuiTools.guiBlit(graphics, icon, x, y, 0, 0, 16, 16, 16, 16);
            } else {
                int time = getTickTime() / pack.getIconDelay();
                int iconIndex = time % pack.getIconAspectRatio();
                GuiTools.guiBlit(graphics, icon, x, y, 0, iconIndex * 16, 16, 16, 16, 16 * pack.getIconAspectRatio());
            }
        }
    }

    private static boolean isMissingPackIcon(Identifier icon) {
        Minecraft client = Minecraft.getInstance();
        var iconTexture = client.getTextureManager().getTexture(icon);
        //#if MC<260400
        return EMPTY_ICON_TEXTURE.equals(iconTexture);
        //#else
        if (iconTexture instanceof SizeTexture texture) {
            return texture.isMissing();
        }
        // 模型包中缺少文件时，资源包仍可提供同路径的图标。
        return client.getResourceManager().getResource(icon).isEmpty();
        //#endif
    }

    private int getTickTime() {
        return (int) System.currentTimeMillis() / 50;
    }

    private void checkIconAnimation(CustomModelPack<E> pack, Identifier icon) {
        var iconTexture = Minecraft.getInstance().getTextureManager().getTexture(icon);
        if (iconTexture instanceof SizeTexture sizeTexture) {
            int width = sizeTexture.getWidth();
            int height = sizeTexture.getHeight();
            if (width >= height) {
                pack.setIconAnimation(CustomModelPack.AnimationState.FALSE);
            } else {
                pack.setIconAnimation(CustomModelPack.AnimationState.TRUE);
                pack.setIconAspectRatio(height / width);
            }
        } else {
            pack.setIconAnimation(CustomModelPack.AnimationState.FALSE);
        }
    }

    /**
     * 绘制所有的模型实体图案
     */
    private void drawEntity(GuiGraphicsExtractor graphics, int middleX, int middleY) {
        // 绘制包信息或搜索模式提示
        if (!isSearchMode) {
            // 获取当前包索引得到的模型列表
            CustomModelPack<E> pack = modelPackList.get(getPackIndex());
            // 绘制包信息
            drawPackInfoText(graphics, pack, middleX, middleY);
        }

        // 使用过滤后的列表
        List<E> displayList = getDisplayModelList();
        int fromIndex = guiNumber.modelFromIndex(getRowIndex());
        if (fromIndex >= displayList.size()) {
            return;
        }
        int toIndex = Math.min(fromIndex + PER_PAGE, displayList.size());

        // 开始绘制实体图案，并往上添加对应模型和材质
        ModelGrid grid = new ModelGrid(middleX, middleY, -38);
        for (E modelItem : displayList.subList(fromIndex, toIndex)) {
            int[] pos = grid.next();
            drawRightEntity(graphics, pos[0], pos[1], modelItem);
        }
    }

    /**
     * 绘制包的文本信息
     */
    private void drawPackInfoText(GuiGraphicsExtractor graphics, CustomModelPack<E> pack, int middleX, int middleY) {
        int offsetY = -80;
        int sideMiddleX = (middleX - 256 / 2) / 2;

        // 绘制包名
        MutableComponent packName = ParseI18n.parse(pack.getPackName());
        List<FormattedText> packSplitName = font.getSplitter().splitLines(packName, (middleX - 256 / 2) - 20, Style.EMPTY);
        for (FormattedText properties : packSplitName) {
            offsetY += 10;
//#if MC<260400
            graphics.centeredText(font, properties.getString(), sideMiddleX, middleY + offsetY, 0xFFffffff);
//#else
            graphics.centeredText(font, properties.getString(Integer.MAX_VALUE), sideMiddleX, middleY + offsetY, 0xFFffffff);
//#endif
        }

        // 如果描述不为空，逐行绘制描述
        for (Component str : ParseI18n.parse(pack.getDescription())) {
            List<FormattedText> split = font.getSplitter().splitLines(str, (middleX - 256 / 2) - 20, Style.EMPTY);
            for (FormattedText properties : split) {
                offsetY += 10;
//#if MC<260400
                graphics.centeredText(font, properties.getString(), sideMiddleX, middleY + offsetY, 0xFF777777);
//#else
                graphics.centeredText(font, properties.getString(Integer.MAX_VALUE), sideMiddleX, middleY + offsetY, 0xFF777777);
//#endif
            }
        }

        // 绘制作者列表
        if (!pack.getAuthor().isEmpty()) {
            for (List<String> textList : Lists.partition(pack.getAuthor(), 2)) {
                offsetY += 10;
                graphics.centeredText(font, Component.literal(textList.toString()).withStyle(ChatFormatting.GOLD),
                        sideMiddleX, middleY + offsetY, 0xFFffffff);
            }
        }

        // 绘制版本信息
        if (pack.getVersion() != null) {
            offsetY += 10;
            graphics.centeredText(font, Component.translatable("gui.touhou_little_maid.skin.text.version", pack.getVersion())
                            .withStyle(ChatFormatting.DARK_AQUA),
                    sideMiddleX, middleY + offsetY, 0xFFffffff);
        }

        // 绘制日期信息
        if (pack.getDate() != null) {
            offsetY += 10;
            graphics.centeredText(font, Component.translatable("gui.touhou_little_maid.skin.text.date", pack.getDate())
                            .withStyle(ChatFormatting.GREEN),
                    sideMiddleX, middleY + offsetY, 0xFFffffff);
        }

        // 绘制最后的翻页数
        graphics.centeredText(font, String.format("%s/%s", getPageIndex() + 1, guiNumber.getPageSize()), middleX, middleY - 118, 0xFFffffff);
    }

    /**
     * 绘制模型对应的文本提示<br>
     * 用遍历方式绘制文本提示，因为绝大多数情况下是空循环体（可能就涉及几个简单的 int 运算）<br>
     * 应该不会存在性能问题<br>
     */
    private void drawTooltips(GuiGraphicsExtractor graphics, int mouseX, int mouseY, int middleX, int middleY) {
        // 使用过滤后的列表
        List<E> displayList = getDisplayModelList();

        int fromIndex = guiNumber.modelFromIndex(getRowIndex());
        if (fromIndex < displayList.size()) {
            int toIndex = Math.min(fromIndex + PER_PAGE, displayList.size());

            ModelGrid grid = new ModelGrid(middleX, middleY, -35);
            for (E modelItem : displayList.subList(fromIndex, toIndex)) {
                int[] pos = grid.next();
                // 判定鼠标所在的位置（命中后只绘制一次提示，其余循环体为空）
                boolean isxInRange = pos[0] - 8 < mouseX && mouseX < pos[0] + 7;
                boolean isyInRange = pos[1] - 23 < mouseY && mouseY < pos[1] + 1;
                if (isxInRange && isyInRange) {
                    drawModelTooltip(graphics, modelItem, mouseX, mouseY);
                }
            }
        }

        // 绘制标签页的文本提示
        int size = guiNumber.getTabSize(getPackIndex());
        for (int index = 0; index < size; index++) {
            boolean isxInRange = middleX - 98 + 28 * index < mouseX && mouseX < middleX - 98 + 28 * index + 28;
            boolean isyInRange = middleY - 108 < mouseY && mouseY < middleY - 108 + 31;
            if (isxInRange && isyInRange) {
                CustomModelPack<E> hoverPack = modelPackList.get(guiNumber.tabToPackIndex(index, getPageIndex()));
                graphics.setTooltipForNextFrame(font, ParseI18n.parse(hoverPack.getPackName()), mouseX, mouseY);
            }
        }

        // 绘制关闭按钮的文本提示
        boolean xInRange = (middleX + 122) < mouseX && mouseX < (middleX + 143);
        boolean yInRange = (middleY - 97) < mouseY && mouseY < (middleY - 80);
        if (xInRange && yInRange) {
            graphics.setTooltipForNextFrame(font, Component.translatable("gui.touhou_little_maid.skin.button.close"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (deltaY != 0) {
            int index = 0;
            // 向上滚
            if (deltaY > 0) {
                index = 1;
            }
            // 向下滚
            if (deltaY < 0) {
                index = -1;
            }
            int row = Math.clamp(getRowIndex() - index, 0, getDisplayRowSize());
            if (row != getRowIndex()) {
                setRowIndex(row);
                this.init();
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // 处理搜索框的点击事件
        if (this.searchBox != null && this.searchBox.mouseClicked(event, doubleClick)) {
            this.setFocused(this.searchBox);
            return true;
        }
        // 检测是否点击了滚动条区域，开始拖拽
        if (canScrollCurrentList() && isOverScrollbar(event.x(), event.y())) {
            this.scrolling = true;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        // 处理搜索框的键盘输入
        if (this.searchBox != null && this.searchBox.isFocused()) {
            if (this.searchBox.keyPressed(event)) {
                return true;
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        return super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        // 处理搜索框的字符输入
        if (this.searchBox != null && this.searchBox.isFocused()) {
            if (this.searchBox.charTyped(event)) {
                return true;
            }
        }
        return super.charTyped(event);
    }

    @Override
    public boolean mouseDragged(@NonNull MouseButtonEvent event, double dx, double dy) {
        if (this.scrolling) {
            int totalRows = getDisplayRowSize();
            if (totalRows <= 0) {
                return true;
            }
            // 滚动条区域：middleY - 61 到 middleY + 66，总高 127，滑块高 15
            int middleY = this.height / 2;
            int scrollTop = middleY - 61;
            int trackHeight = 127;
            int thumbHeight = 15;
            double dragRange = trackHeight - thumbHeight;
            if (dragRange <= 0) {
                return true;
            }
            double progress = Math.clamp((event.y() - scrollTop - thumbHeight / 2.0) / dragRange, 0.0, 1.0);
            int newRow = Math.clamp((int) Math.round(progress * totalRows), 0, totalRows);
            if (newRow != getRowIndex()) {
                setRowIndex(newRow);
                this.init();
            }
            return true;
        } else {
            return super.mouseDragged(event, dx, dy);
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        this.scrolling = false;
        return super.mouseReleased(event);
    }

    /**
     * 搜索文本变化时的回调
     *
     * @param text 新的搜索文本
     */
    private void onSearchTextChanged(String text) {
        if (!this.searchText.equals(text)) {
            this.searchText = text;
            this.setRowIndex(0);
            this.init();
        }
    }

    /**
     * 根据搜索文本重建过滤后的模型列表（仅在 init 时调用，不在每帧触发）
     */
    private void updateFilteredModelList() {
        if (!isSearchMode || StringUtils.isBlank(searchText)) {
            // 非搜索模式或无搜索文本时，显示全部模型
            filteredModelList = allModelsList;
            return;
        }
        // 有搜索文本时，从所有模型中过滤
        String lowerSearchText = searchText.toLowerCase(Locale.ENGLISH).trim();
        List<E> result = new ArrayList<>(Math.min(allModelsList.size(), 256));
        for (E model : allModelsList) {
            if (filterKeyWord(model, lowerSearchText)) {
                result.add(model);
            }
        }
        filteredModelList = result;
    }

    /**
     * 判断当前模型信息是否包含关键词。不区分大小写。
     *
     * @param model   模型
     * @param keyword 关键词
     */
    private boolean filterKeyWord(E model, String keyword) {
        // 先尝试匹配模型名
        String modelName = ParseI18n.getI18nValue(model.getName());
        if (modelName.toLowerCase(Locale.ENGLISH).contains(keyword)) {
            return true;
        }

        // 然后是描述
        for (String desc : model.getDescription()) {
            String descText = ParseI18n.getI18nValue(desc);
            if (descText.toLowerCase(Locale.ENGLISH).contains(keyword)) {
                return true;
            }
        }

        // 最后是 ID 匹配
        String modelId = model.getModelId().toString().toLowerCase(Locale.ENGLISH);
        return modelId.contains(keyword);
    }

    /**
     * 获取当前应该显示的模型列表（原始列表或过滤后的列表）
     *
     * @return 显示的模型列表
     */
    private List<E> getDisplayModelList() {
        if (isSearchMode) {
            // 搜索模式下，使用所有模型列表或过滤后的列表
            return Objects.requireNonNullElseGet(filteredModelList, () ->
                    Objects.requireNonNullElse(allModelsList, Collections.emptyList()));
        } else {
            // 正常模式下，使用当前包的模型列表或过滤后的列表
            return modelPackList.get(getPackIndex()).getModelList();
        }
    }

    /**
     * 获取当前显示列表的实际行数
     */
    private int getDisplayRowSize() {
        List<E> displayList = getDisplayModelList();
        if (displayList == null || displayList.isEmpty()) {
            return 0;
        }
        int row = (displayList.size() - 1) / GRID_COLUMNS + 1;  // GRID_COLUMNS 是每行模型数
        return Math.max(row - GRID_ROWS, 0);  // GRID_ROWS 是可见行数，超过整页才能滚动
    }

    /**
     * 在所有pack中查找包含指定模型的pack
     *
     * @param model 要查找的模型
     * @return 包含该模型的pack，如果未找到则返回null
     */
    private CustomModelPack<E> findPackForModel(E model) {
        for (CustomModelPack<E> pack : modelPackList) {
            if (pack.getModelList().contains(model)) {
                return pack;
            }
        }
        return null;
    }

    /**
     * 判断当前列表是否可以滚动
     */
    private boolean canScrollCurrentList() {
        if (isSearchMode) {
            List<E> displayList = getDisplayModelList();
            int modelSize = displayList.size() - GRID_COLUMNS * getRowIndex();
            return modelSize > GRID_COLUMNS * GRID_ROWS;  // 超过一整页（5行x11列）才能滚动
        } else {
            return guiNumber.canScroll(getPackIndex(), getRowIndex());
        }
    }

    /**
     * 获取当前滚动条位置（0.0-1.0）
     */
    private float getCurrentScrollPosition() {
        if (isSearchMode) {
            List<E> displayList = getDisplayModelList();
            if (displayList.isEmpty()) {
                return 0;
            }
            int totalRows = (displayList.size() - 1) / GRID_COLUMNS;
            int maxScroll = Math.max(totalRows - (GRID_ROWS - 1), 0);
            if (maxScroll == 0) {
                return 0;
            }
            return Math.clamp((float) (getRowIndex() * (1.0 / maxScroll)), 0, 1);
        } else {
            return guiNumber.getCurrentScroll(getPackIndex(), getRowIndex());
        }
    }

    /**
     * 判断鼠标坐标是否在滚动条区域内
     */
    private boolean isOverScrollbar(double mouseX, double mouseY) {
        int middleX = this.width / 2 + 50;
        int middleY = this.height / 2;
        // 滚动条 X：middleX - 256/2 + 254，宽度 12
        int scrollBarX = middleX - 256 / 2 + 254;
        // 滚动条 Y：middleY - 61 到 middleY + 66
        int scrollBarTop = middleY - 61;
        int scrollBarBottom = middleY + 66;
        return mouseX >= scrollBarX && mouseX <= scrollBarX + 12
                && mouseY >= scrollBarTop && mouseY < scrollBarBottom;
    }

    protected void onClickCloseButton() {
        this.onClose();
    }

    /**
     * 绘制单个模型在鼠标悬停时的提示文本（名称、描述、额外提示、包名等）
     */
    private void drawModelTooltip(GuiGraphicsExtractor graphics, E modelItem, int mouseX, int mouseY) {
        List<String> str = new ArrayList<>();
        // 模型名称
        str.add(modelItem.getName());
        // 描述
        str.addAll(modelItem.getDescription());
        List<Component> tooltips = ParseI18n.parse(str);
        addModelCustomTips(modelItem, tooltips);
        if (!modelItem.getName().equals(ENCRYPT_EGG_NAME) && !modelItem.getName().equals(NORMAL_EGG_NAME)) {
            tooltips.add(Component.translatable("gui.touhou_little_maid.skin.tooltips.show_details")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        // 开启高级提示时，显示模型 ID
        if (net.minecraft.client.Minecraft.getInstance().options.advancedItemTooltips) {
            tooltips.add(Component.literal(modelItem.getModelId().toString()).withStyle(ChatFormatting.DARK_GRAY));
        }
        // 包名：搜索模式下需查找模型所属 pack，否则直接取当前 pack
        if (isSearchMode) {
            CustomModelPack<E> modelPack = findPackForModel(modelItem);
            if (modelPack != null) {
                tooltips.add(ParseI18n.parse(modelPack.getPackName()).withStyle(ChatFormatting.BLUE));
            }
        } else {
            tooltips.add(ParseI18n.parse(modelPackList.get(getPackIndex()).getPackName()).withStyle(ChatFormatting.BLUE));
        }
        graphics.setTooltipForNextFrame(font, tooltips, Optional.empty(), mouseX, mouseY);
    }

    /**
     * 模型网格游标：从原点出发按 11 列 x 5 行铺开，列间距 20、行间距 30，第 11 列后换行。
     * 被模型按键、实体图案、悬停提示三处复用，保证三者坐标一致。
     */
    private static final class ModelGrid {
        private final int originX;
        private final int originY;
        private int offsetX = -100;
        private int offsetY;

        private ModelGrid(int middleX, int middleY) {
            this(middleX, middleY, -35);
        }

        private ModelGrid(int middleX, int middleY, int startOffsetY) {
            this.originX = middleX;
            this.originY = middleY;
            this.offsetY = startOffsetY;
        }

        /**
         * 返回当前格子相对屏幕的 [x, y]，并推进到下一个格子
         */
        private int[] next() {
            int x = originX + offsetX;
            int y = originY + offsetY;
            offsetX += 20;
            if (offsetX > 105) {
                offsetX = -100;
                offsetY += 30;
            }
            return new int[]{x, y};
        }
    }
}
