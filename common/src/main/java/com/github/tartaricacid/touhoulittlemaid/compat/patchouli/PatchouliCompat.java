package com.github.tartaricacid.touhoulittlemaid.compat.patchouli;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.api.event.client.OpenPatchouliBookEvent;
import com.github.tartaricacid.touhoulittlemaid.init.registry.CompatMods;
import com.github.tartaricacid.touhoulittlemaid.platform.EnvHelper;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * 帕秋莉手册（Patchouli）软集成。
 *
 * <p>通过反射隔离可选依赖；26.3 社区版 API 仅用于编译手册页面与多方块注册。
 * <ul>
 *     <li>未安装 Patchouli 时不崩、不引用任何 Patchouli 类；</li>
 *     <li>安装 Patchouli 时，监听 {@link OpenPatchouliBookEvent} 并打开对应手册。</li>
 * </ul>
 *
 * <p>注意：26.3 中原 {@code ResourceLocation} 已重命名为 {@code Identifier}，因此这里<b>不能</b>
 * 以 {@code .class} 字面量引用任何旧类型（否则该类在 Patchouli 未安装时也会因类加载失败而崩溃），
 * 按当前 API 的准确参数类型解析方法，并以 {@link Identifier} 作为实参传入。
 *
 * <p>监听的注册走加载器无关的事件派发（{@code Platform.registerEvent}）：
 * NeoForge 端经 {@code MaidEventBridge} 桥接到事件总线，Fabric 端经 {@code FabricEventDispatcher}，
 * 与 {@code MaidSideTabs} 中 {@code Platform.get().postEvent(...)} 的投递保持一致。
 */
public final class PatchouliCompat {
    private static final Identifier BOOK_ID = Identifier.fromNamespaceAndPath(TouhouLittleMaid.MOD_ID, "memorizable_gensokyo");
    private static final String PATCHOULI_API = "vazkii.patchouli.api.PatchouliAPI";

    private PatchouliCompat() {
    }

    public static void init() {
        if (!Platform.get().isModLoaded(CompatMods.PATCHOULI)) {
            return;
        }
        MultiblockRegistry.init();
        // 仅在客户端打开手册 GUI（openBookGUI 是客户端 API）
        if (EnvHelper.isClient()) {
            Platform.get().registerEvent(OpenPatchouliBookEvent.class, PatchouliCompat::onOpenBook);
        }
    }

    private static void onOpenBook(OpenPatchouliBookEvent event) {
        Identifier uid = event.getTask().getUid();
        if (!uid.getNamespace().equals(TouhouLittleMaid.MOD_ID)) {
            return;
        }
        openBookGui(BOOK_ID);
    }

    /**
     * 反射调用 {@code PatchouliAPI.get().openBookGUI(Identifier)} 的客户端单参重载。
     *
     * @return 是否成功触发（Patchouli 缺失或方法签名变化则返回 {@code false}）
     */
    public static boolean openBookGui(Identifier bookId) {
        try {
            Class<?> apiClass = Class.forName(PATCHOULI_API);
            Object api = apiClass.getMethod("get").invoke(null);
            if (api == null) {
                return false;
            }
            // 选择单参的 openBookGUI 重载（客户端重载），形参即书 ID
            java.lang.reflect.Method method = apiClass.getMethod("get").getReturnType()
                    .getMethod("openBookGUI", Identifier.class);
            if (method == null) {
                return false;
            }
            method.invoke(api, bookId);
            return true;
        } catch (Throwable t) {
            TouhouLittleMaid.LOGGER.warn("Failed to open Patchouli book {}: {}", bookId, t.getMessage());
            return false;
        }
    }

    /**
     * 反射取得帕秋莉手册的物品栈，用于放进创造栏 / 成就奖励。
     *
     * @return 取不到时返回 {@link ItemStack#EMPTY}
     */
    public static ItemStack getBookStack(Identifier bookId) {
        try {
            Class<?> apiClass = Class.forName(PATCHOULI_API);
            Object api = apiClass.getMethod("get").invoke(null);
            if (api == null) {
                return ItemStack.EMPTY;
            }
            java.lang.reflect.Method method = apiClass.getMethod("get").getReturnType()
                    .getMethod("getBookStack", Identifier.class);
            if (method == null) {
                return ItemStack.EMPTY;
            }
            Object stack = method.invoke(api, bookId);
            return stack instanceof ItemStack itemStack ? itemStack : ItemStack.EMPTY;
        } catch (Throwable t) {
            TouhouLittleMaid.LOGGER.warn("Failed to get Patchouli book stack {}: {}", bookId, t.getMessage());
            return ItemStack.EMPTY;
        }
    }

    public static Identifier bookId() {
        return BOOK_ID;
    }
}
