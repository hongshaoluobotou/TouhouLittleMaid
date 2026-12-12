package com.github.tartaricacid.touhoulittlemaid.client.gui.entity;

import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.mojang.blaze3d.Blaze3D;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.client.download.InfoGetManager;
import com.github.tartaricacid.touhoulittlemaid.entity.info.ServerCustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.client.download.pojo.DownloadInfo;
import com.github.tartaricacid.touhoulittlemaid.client.download.pojo.DownloadStatus;
import com.github.tartaricacid.touhoulittlemaid.client.gui.widget.button.FlatColorButton;
import com.github.tartaricacid.touhoulittlemaid.client.gui.widget.button.GuiDownloadButton;
import com.github.tartaricacid.touhoulittlemaid.client.gui.widget.button.PackInfoButton;
import com.github.tartaricacid.touhoulittlemaid.client.resource.loader.CustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.network.message.OpenMaidGuiPackage;
import com.github.tartaricacid.touhoulittlemaid.util.GuiTools;
import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

import java.net.URI;

public class ModelDownloadGui extends Screen {
    private static final Identifier BG = IdentifierUtil.modLoc("textures/gui/download_background.png");
    private static final String PACK_FILE_SUFFIX = ".zip";
    private final Map<Long, String> crc32Infos = Maps.newHashMap();
    private final List<DownloadInfo> showInfos = Lists.newArrayList();
    private final EntityMaid maid;
    private Condition condition = Condition.ALL;
    private EditBox textField;
    private boolean needReload = false;
    private int selectIndex = -1;
    private int currentPage;
    private int x;
    private int y;

    public ModelDownloadGui(EntityMaid maid) {
        super(Component.literal("New Model Pack Download GUI"));
        this.getCrc32Infos();
        this.checkDownloadInfo();
        this.maid = maid;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        this.x = (width - 420) / 2;
        this.y = (height - 240) / 2;
        this.initShowInfos();
        this.addBaseButtons();
        this.addPackButtons();
        this.addPageButtons();
        this.addPackHandleButtons();
        this.addSearchBox();
    }

    private void addSearchBox() {
        String textCache = textField == null ? "" : textField.getValue();
        boolean focus = textField != null && textField.isFocused();
        textField = new EditBox(net.minecraft.client.Minecraft.getInstance().font, x + 273, y + 78, 144, 16, Component.empty());
        textField.setTextColor(0xF3EFE0);
        textField.setFocused(focus);
        textField.setValue(textCache);
        textField.moveCursorToEnd(net.minecraft.client.Minecraft.getInstance().hasShiftDown());
        this.addWidget(this.textField);
    }

    private void addPackHandleButtons() {
        if (0 <= this.selectIndex && this.selectIndex < this.showInfos.size()) {
            DownloadInfo info = this.showInfos.get(this.selectIndex);
            this.addRenderableWidget(new FlatColorButton(x + 272, y + 50, 20, 20, Component.empty(), b -> openPackWebsite(info))
                    .setTooltips("gui.touhou_little_maid.resources_download.open_link"));
            this.addRenderableWidget(new GuiDownloadButton(x + 294, y + 50, 102, 20, info, b -> {
                if (info.getStatus() == DownloadStatus.NOT_DOWNLOAD) {
                    info.setStatus(DownloadStatus.DOWNLOADING);
                    InfoGetManager.downloadPack(info);
                    this.init();
                } else if (info.getStatus() == DownloadStatus.NEED_UPDATE) {
                    this.updatePack(info);
                }
            }));
            this.addRenderableWidget(new FlatColorButton(x + 398, y + 50, 20, 20, Component.empty(), b -> deletePack(info))
                    .setTooltips("gui.touhou_little_maid.resources_download.delete"));
        }
    }

    private void addPageButtons() {
        this.addRenderableWidget(new FlatColorButton(x, y + 218, 40, 20, Component.literal("<"), b -> {
            if (this.currentPage > 0) {
                this.currentPage--;
                this.init();
            }
        }));
        this.addRenderableWidget(new FlatColorButton(x + 228, y + 218, 40, 20, Component.literal(">"), b -> {
            if ((this.currentPage * 4 + 4) <= this.showInfos.size()) {
                this.currentPage++;
                this.init();
            }
        }));
    }

    private void addPackButtons() {
        int startIndex = currentPage * 4;
        for (int i = startIndex; i < startIndex + 4; i++) {
            if (i >= this.showInfos.size()) {
                break;
            }
            DownloadInfo info = this.showInfos.get(i);
            int yOffset = y + 26 + (i - startIndex) * 48;
            final int tmp = i;
            PackInfoButton button = new PackInfoButton(x, yOffset, info, b -> {
                this.selectIndex = tmp;
                this.init();
            });
            if (this.selectIndex == i) {
                button.setSelect(true);
            }
            this.addRenderableWidget(button);
        }
    }

    private void addBaseButtons() {
        int i = 0;
        for (Condition c : Condition.values()) {
            int width = 52;
            int xPos = x + (width + 2) * i;
            String key = c.name().toLowerCase(Locale.US);
            String nameKey = "gui.touhou_little_maid.resources_download." + key;
            String descKey = nameKey + ".tips";
            Button button = Button.builder(Component.translatable(nameKey), b -> setCondition(c)).size(width, 20)
                    .pos(xPos, y + 3).tooltip(Tooltip.create(Component.translatable(descKey))).build();
            if (this.condition.equals(c)) {
                button.active = false;
            }
            this.addRenderableWidget(button);
            i++;
        }
        this.addRenderableWidget(new FlatColorButton(x + 400, y + 2, 20, 20, Component.empty(),
                b -> {
                    if (this.maid != null) {
                        NetworkHandler.sendToServer(new OpenMaidGuiPackage(this.maid.getId()));
                    }
                }).setTooltips("gui.touhou_little_maid.skin.button.close"));
        this.addRenderableWidget(Button.builder(Component.translatable("gui.touhou_little_maid.resources_download.open_folder"), b -> Blaze3D.openPath(CustomPackLoader.PACK_FOLDER))
                .pos(x + 270, y + 218).size(150, 20).build());
    }

    private void initShowInfos() {
        this.showInfos.clear();

        switch (this.condition) {
            case MAID -> this.showInfos.addAll(InfoGetManager.getTypedDownloadInfoList(DownloadInfo.TypeEnum.MAID));
            case CHAIR -> this.showInfos.addAll(InfoGetManager.getTypedDownloadInfoList(DownloadInfo.TypeEnum.CHAIR));
            case SOUND -> this.showInfos.addAll(InfoGetManager.getTypedDownloadInfoList(DownloadInfo.TypeEnum.SOUND));
            case UPDATE -> this.showInfos.addAll(InfoGetManager.DOWNLOAD_INFO_LIST_ALL.stream()
                    .filter(info -> info.getStatus() == DownloadStatus.NEED_UPDATE).toList());
            default -> this.showInfos.addAll(InfoGetManager.DOWNLOAD_INFO_LIST_ALL);
        }

        if (textField != null && StringUtils.isNotBlank(textField.getValue())) {
            String search = this.textField.getValue().toLowerCase(Locale.US);
            this.showInfos.removeIf(info -> !info.getKeyword().contains(search));
        }
    }

    @Override
//#if MC<260400
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float pPartialTick) {
//#else
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        float pPartialTick = graphics.partialTicks();
//#endif
        this.renderBase(graphics);
        this.renderSearchBox(graphics, mouseX, mouseY, pPartialTick);
        this.renderPageNumber(graphics);
//#if MC<260400
        super.extractRenderState(graphics, mouseX, mouseY, pPartialTick);
//#else
        super.extractRenderState(graphics);
//#endif
        this.renderBaseButtons(graphics);
        this.renderPackHandleButtons(graphics);
        this.renderNoDataTips(graphics);
        this.renderables.stream().filter(b -> b instanceof FlatColorButton).forEach(b -> ((FlatColorButton) b).renderToolTip(graphics, this, mouseX, mouseY));
    }

    private void renderNoDataTips(GuiGraphicsExtractor graphics) {
        if (!InfoGetManager.DOWNLOAD_INFO_LIST_ALL.isEmpty()) {
            return;
        }
        List<FormattedCharSequence> split = font.split(Component.translatable("gui.touhou_little_maid.resources_download.fail"), 200);
        int yOffset = y + 100;
        for (FormattedCharSequence sequence : split) {
            graphics.centeredText(font, sequence, x + 134, yOffset, 0xFFFF5555);
            yOffset += 12;
        }
    }

    private void renderPageNumber(GuiGraphicsExtractor graphics) {
        int maxPage = (this.showInfos.size() - 1) / 4;
        String pageInfo = String.format("%d/%d", currentPage + 1, maxPage + 1);
        graphics.text(font, pageInfo, x + 134 - font.width(pageInfo) / 2, y + 227 - font.lineHeight / 2, 0xFFF3EFE0);
    }

    private void renderPackHandleButtons(GuiGraphicsExtractor graphics) {
        if (0 <= this.selectIndex && this.selectIndex < this.showInfos.size()) {
            DownloadInfo info = this.showInfos.get(this.selectIndex);
            graphics.centeredText(font, Component.translatable(info.getName()), x + 345, y + 34, 0xFFFFFFFF);
            GuiTools.guiBlit(graphics, BG, x + 400, y + 52, 0, 16, 16, 16);
            GuiTools.guiBlit(graphics, BG, x + 274, y + 52, 16, 16, 16, 16);
        }
    }

    private void renderBaseButtons(GuiGraphicsExtractor graphics) {
        GuiTools.guiBlit(graphics, BG, x + 402, y + 4, 32, 16, 16, 16);
    }

    private void renderSearchBox(GuiGraphicsExtractor graphics, int pMouseX, int pMouseY, float pPartialTick) {
        graphics.text(font, Component.translatable("gui.touhou_little_maid.resources_download.hot_search"), x + 274, y + 102, 0xFFFFFFFF);
        graphics.textWithWordWrap(font, Component.translatable("gui.touhou_little_maid.resources_download.hot_search_key"),
                x + 274, y + 115, 146, 0xFFAAAAAA);
//#if MC<260400
        textField.extractRenderState(graphics, pMouseX, pMouseY, pPartialTick);
//#else
        textField.extractRenderState(graphics);
//#endif
        if (textField.getValue().isEmpty() && !textField.isFocused()) {
            graphics.text(font, Component.translatable("gui.touhou_little_maid.resources_download.search").withStyle(ChatFormatting.ITALIC), x + 277, y + 83, 0xFF777777);
        }
    }

    private void renderBase(GuiGraphicsExtractor graphics) {
        graphics.fillGradient(0, 0, this.width, this.height, 0xe2_000000, 0xe2_000000);
        graphics.fillGradient(x + 270, y + 26, x + 420, y + 72, 0xff_232221, 0xff_232221);
        graphics.fillGradient(x + 270, y + 74, x + 420, y + 216, 0xff_232221, 0xff_232221);
    }

    @Override
    public void resize(int width, int height) {
        String value = this.textField.getValue();
        super.resize(width, height);
        this.textField.setValue(value);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.textField.mouseClicked(event, doubleClick)) {
            this.setFocused(this.textField);
            return true;
        } else if (this.textField.isFocused()) {
            this.textField.setFocused(false);
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (textField == null) {
            return false;
        }
        String perText = this.textField.getValue();
        if (this.textField.charTyped(event)) {
            if (!Objects.equals(perText, this.textField.getValue())) {
                this.currentPage = 0;
                this.init();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        boolean hasKeyCode = InputConstants.getKey(event).getNumericKeyValue().isPresent();
        String preText = this.textField.getValue();
        if (hasKeyCode) {
            return true;
        }
        if (this.textField.keyPressed(event)) {
            if (!Objects.equals(preText, this.textField.getValue())) {
                this.currentPage = 0;
                this.init();
            }
            return true;
        } else {
            return this.textField.isFocused() && this.textField.isVisible() && event.key() != 256 || super.keyPressed(event);
        }
    }

    @Override
    protected void insertText(String text, boolean overwrite) {
        if (overwrite) {
            this.textField.setValue(text);
        } else {
            this.textField.insertText(text);
        }
    }

    @Override
    public void onClose() {
        if (this.needReload && net.minecraft.client.Minecraft.getInstance().player != null) {
            ScreenUtil.setTitle(Component.translatable("gui.touhou_little_maid.resources_download.need_reload.title"));
            ScreenUtil.setSubtitle(Component.translatable("gui.touhou_little_maid.resources_download.need_reload.subtitle"));
            net.minecraft.client.Minecraft.getInstance().player.sendSystemMessage(Component.translatable("gui.touhou_little_maid.resources_download.need_reload.subtitle"));
        }
        super.onClose();
    }

    private void getCrc32Infos() {
        this.crc32Infos.clear();
        try {
            Files.walkFileTree(CustomPackLoader.PACK_FOLDER, EnumSet.noneOf(FileVisitOption.class), 1, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    if (file.getFileName().toString().endsWith(PACK_FILE_SUFFIX)) {
                        crc32Infos.put(FileUtils.checksumCRC32(file.toFile()), file.toFile().getName());
                    }
                    return super.visitFile(file, attrs);
                }
            });
        } catch (IOException e) {
            TouhouLittleMaid.LOGGER.error("Failed to scan custom pack CRC32 info", e);
        }
    }

    private void checkDownloadInfo() {
        for (DownloadInfo info : InfoGetManager.DOWNLOAD_INFO_LIST_ALL) {
            // 关键修复：此前第一段 if 把「正在 DOWNLOADING 的包」以外全部重置为 NOT_DOWNLOAD，
            // 但 CRC 命中分支只保护了 NOT_DOWNLOAD 重置，没保护 DOWNLOADING——CRC 命中会强行把
            // 「正在下载中」的包覆盖成 DOWNLOADED；反之卡死的 DOWNLOADING 状态会跨 GUI 会话永久保留。
            // 现在：在途下载（InfoGetManager 维护的集合）保持 DOWNLOADING 不动；
            // 非在途且仍为 DOWNLOADING 的死态，重置回 NOT_DOWNLOAD；
            // CRC 命中分支不得覆盖 DOWNLOADING（正在下载的包不应被误判为已完成）。
            boolean inFlight = InfoGetManager.isPackInFlight(info.getFileName());
            if (inFlight) {
                // 进行中的下载保持 DOWNLOADING，跳过状态覆盖（CRC 命中也不覆盖）
                continue;
            }
            if (info.getStatus() == DownloadStatus.DOWNLOADING) {
                // 不在途却仍是 DOWNLOADING：这是上次会话残留的死态，重置回 NOT_DOWNLOAD
                info.setStatus(DownloadStatus.NOT_DOWNLOAD);
            }
            for (Long crc32 : this.crc32Infos.keySet()) {
                if (crc32.equals(info.getChecksum())) {
                    info.setStatus(DownloadStatus.DOWNLOADED);
                    break;
                }
                if (info.getOldVersion().contains(crc32)) {
                    info.setStatus(DownloadStatus.NEED_UPDATE);
                    break;
                }
            }
        }
    }

    private void setCondition(Condition condition) {
        if (this.condition != condition) {
            this.condition = condition;
            this.currentPage = 0;
            this.init();
        }
    }

    private void openPackWebsite(DownloadInfo info) {
        String website = info.getWebsite();
        if (StringUtils.isNotBlank(website)) {
            // 规整链接：info.json 里可能只是裸域名（如 www.xxx.com），缺少协议头时
            // Blaze3D.openUri -> SDL_OpenURL 无法识别，会静默失败（表现为「点击无反应」）。
            // 这里补上 https:// 再交给 26.3 的 Blaze3D.openUri（原 Util.OS.openUri 的更名目标）。
            String normalized = website;
            if (!normalized.contains("://")) {
                normalized = "https://" + normalized;
            }
            try {
                URI uri = URI.create(normalized);
                ScreenUtil.setScreen(new ConfirmLinkScreen(yes -> {
                    if (yes) {
                        Blaze3D.openUri(uri);
                    }
                    ScreenUtil.setScreen(this);
                }, uri, false));
            } catch (IllegalArgumentException e) {
                // 链接格式非法导致 URI 解析失败时，至少打个日志，而不是让点击彻底无反应
                TouhouLittleMaid.LOGGER.error("Failed to open author website, invalid URI: {}", website, e);
            }
        }
    }

    private void deletePack(DownloadInfo info) {
        Set<String> deleteFiles = this.getDeleteFiles(info);
        if (info.getStatus() == DownloadStatus.DOWNLOADED || info.getStatus() == DownloadStatus.NEED_UPDATE) {
            ScreenUtil.setScreen(new ConfirmScreen(yes -> this.deleteFilesAndReload(yes, deleteFiles),
                    Component.translatable("gui.touhou_little_maid.resources_download.delete.confirm"),
                    Component.translatable(info.getName())));
        }
    }

    private void updatePack(DownloadInfo info) {
        Set<String> deleteFiles = this.getDeleteFiles(info);
        this.deleteFiles(deleteFiles);
        // 更包 = 先删旧文件再下载新文件：删文件后必须走全量重扫，否则旧 model id / settings
        // 仍残留在服务端全局表中（增量加载不会清除旧数据），导致客户端换了模型、服务端却还认旧 id。
        ServerCustomPackLoader.reloadPacks();
        info.setStatus(DownloadStatus.DOWNLOADING);
        InfoGetManager.downloadPack(info);
        this.needReload = true;
        this.getCrc32Infos();
        this.checkDownloadInfo();
        this.init();
    }

    @NotNull
    private Set<String> getDeleteFiles(DownloadInfo info) {
        Set<String> deleteFiles = Sets.newHashSet();
        deleteFiles.add(info.getFileName());
        info.getOldVersion().forEach(version -> {
            if (crc32Infos.containsKey(version)) {
                deleteFiles.add(crc32Infos.get(version));
            }
        });
        return deleteFiles;
    }

    private void deleteFiles(Set<String> deleteFiles) {
        for (String fileName : deleteFiles) {
            try {
                Path file = CustomPackLoader.PACK_FOLDER.resolve(fileName);
                if (Files.isRegularFile(file)) {
                    Files.delete(file);
                }
            } catch (IOException e) {
                TouhouLittleMaid.LOGGER.error("Failed to delete custom pack file {}", fileName, e);
            }
        }
    }

    private void deleteFilesAndReload(boolean yes, Set<String> deleteFiles) {
        if (yes) {
            this.deleteFiles(deleteFiles);
            // 删包后必须全量重扫：被删包里的 model id / settings 要从服务端全局表清除，
            // 增量加载做不到（它只并入、不剔除），故走 reloadPacks() 全量，保证不残留脏数据。
            ServerCustomPackLoader.reloadPacks();
            this.needReload = true;
            this.getCrc32Infos();
            this.checkDownloadInfo();
            this.init();
        }
        ScreenUtil.setScreen(this);
    }

    public enum Condition {
        ALL, MAID, CHAIR, SOUND, UPDATE
    }
}
