package com.github.tartaricacid.touhoulittlemaid.client.input;

import com.github.tartaricacid.touhoulittlemaid.api.event.InteractMaidEvent;
import com.github.tartaricacid.touhoulittlemaid.client.gui.item.NameTagGui;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.network.NetworkHandler;
import com.github.tartaricacid.touhoulittlemaid.network.message.ai.OpenMaidAIChatPacket;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.AIConfig;
import com.github.tartaricacid.touhoulittlemaid.util.migrate.ScreenUtil;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 客户端按键分发（加载器无关）。
 *
 * <p>两个加载器都在按键事件里调用 {@link #onKey(int, KeyEvent)}：
 * NeoForge 由 {@code InputEvent.Key} 提供，Fabric 由 {@code KeyboardHandler} 的 mixin 提供。
 */
public final class MaidClientKeyHandler {
    private MaidClientKeyHandler() {
    }

    /**
     * 处理按键
     *
     * @param action 按键动作（{@link InputConstants#PRESS} / {@link InputConstants#RELEASE}）
     * @param event  原始按键事件
     */
    public static void onKey(int action, KeyEvent event) {
        sttKey(action, event);
        dismountKey(action, event);
        aiChatKey(action, event);
    }

    private static void sttKey(int action, KeyEvent event) {
        if (!MaidKeyMappings.STT_CHAT_KEY.matches(event)) {
            return;
        }
        STTChatHandler.onKey(action);
    }

    private static void dismountKey(int action, KeyEvent event) {
        if (action != InputConstants.RELEASE || !MaidKeyMappings.DISMOUNT_KEY.matches(event)) {
            return;
        }
        MaidKeyMappings.DISMOUNT_KEY.consumeClick();
        DismountBroomHandler.onKey();
    }

    private static void aiChatKey(int action, KeyEvent event) {
        if (action != InputConstants.PRESS || !AIConfig.LLM_ENABLED.get()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        KeyMapping keyChat = mc.options.keyChat;
        if (!keyChat.matches(event) || !STTChatHandler.isInGame()) {
            return;
        }
        EntityMaid maid = maidCheck();
        if (maid == null) {
            return;
        }
        keyChat.consumeClick();
        // 先通过服务端鉴权，服务端回包后再打开客户端界面
        NetworkHandler.sendToServer(new OpenMaidAIChatPacket(maid));
    }

    @Nullable
    private static EntityMaid maidCheck() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) {
            return null;
        }
        HitResult hitResult = Minecraft.getInstance().hitResult;
        if (!(hitResult instanceof EntityHitResult entityHitResult)) {
            return null;
        }
        if (!(entityHitResult.getEntity() instanceof EntityMaid maid)) {
            return null;
        }
        if (!maid.isOwnedBy(player)) {
            return null;
        }
        return maid;
    }

    /**
     * 手持命名牌与女仆交互时打开命名界面（客户端行为）
     */
    public static void onInteractMaid(InteractMaidEvent event) {
        ItemStack stack = event.getStack();
        Player player = event.getPlayer();
        EntityMaid maid = event.getMaid();
        if (stack.get(DataComponents.CUSTOM_NAME) == null
            && player.getMainHandItem().getItem() == Items.NAME_TAG
            && player.equals(maid.getOwner())) {
            if (player.level.isClientSide()) {
                ScreenUtil.setScreen(new NameTagGui(maid));
            }
            event.setCanceled(true);
        }
    }
}
