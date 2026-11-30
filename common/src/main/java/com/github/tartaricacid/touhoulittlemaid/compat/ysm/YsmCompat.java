package com.github.tartaricacid.touhoulittlemaid.compat.ysm;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.inventory.tooltip.YsmMaidInfo;
import com.github.tartaricacid.touhoulittlemaid.platform.Platform;
import net.minecraft.nbt.CompoundTag;
import org.apache.commons.lang3.StringUtils;

/**
 * YSM（Yes Steve Model）软依赖联动契约。
 *
 * <p>本类只持有加载器无关的安装判定与数据读取逻辑，不触达任何 {@code net.neoforged} /
 * {@code net.fabricmc} API。版本比较使用自带的 {@link #isVersionAtLeast(String, String)}，
 * 避免依赖 {@code org.apache.maven.artifact.versioning}（Fabric 端不保证可用）。
 */
public final class YsmCompat {
    public static final String MOD_ID = "yes_steve_model";
    /** 联动所需的最低 YSM 版本。 */
    private static final String MIN_VERSION = "2.3.3";
    private static boolean INSTALLED = false;
    private static boolean INITIALIZED = false;

    private YsmCompat() {
    }

    /**
     * 探测 YSM 是否安装并满足版本门槛。幂等：重复调用无副作用。
     *
     * <p>未安装（开发环境下可能拿不到版本号）时，若处于开发环境则仍视为已安装，
     * 以便本地联调。
     */
    public static synchronized void init() {
        if (INITIALIZED) {
            return;
        }
        INITIALIZED = true;
        if (!Platform.get().isModLoaded(MOD_ID)) {
            INSTALLED = false;
            return;
        }
        INSTALLED = Platform.get().getModVersion(MOD_ID)
                .map(version -> isVersionAtLeast(version, MIN_VERSION))
                .orElseGet(Platform.get()::isDevelopmentEnvironment);
    }

    public static boolean isInstalled() {
        return INSTALLED;
    }

    /**
     * 从女仆存档数据读取 YSM 模型信息。未安装时直接返回 {@link YsmMaidInfo#EMPTY}。
     *
     * <p>使用的标签常量由 {@link EntityMaid} 定义（并发子代理恢复），与旧版一致：
     * {@code IS_YSM_MODEL_TAG} / {@code YSM_MODEL_ID_TAG} / {@code YSM_MODEL_TEXTURE_TAG} /
     * {@code YSM_MODEL_NAME_TAG}。
     */
    public static YsmMaidInfo getYsmMaidInfo(CompoundTag maidData) {
        if (isInstalled()) {
            boolean isYsmModel = maidData.getBooleanOr(EntityMaid.IS_YSM_MODEL_TAG, false);
            String ysmModelId = maidData.getStringOr(EntityMaid.YSM_MODEL_ID_TAG, StringUtils.EMPTY);
            String ysmTextureId = maidData.getStringOr(EntityMaid.YSM_MODEL_TEXTURE_TAG, StringUtils.EMPTY);
            String ysmName = maidData.getStringOr(EntityMaid.YSM_MODEL_NAME_TAG, StringUtils.EMPTY);
            return new YsmMaidInfo(isYsmModel, ysmModelId, ysmTextureId, ysmName);
        }
        return YsmMaidInfo.EMPTY;
    }

    /**
     * 加载器无关、Maven 无关的版本比较：按 {@code .} 分段，逐段比较数字；
     * 非数字段按字典序处理；解析失败或版本为空时视为开发环境，返回 {@code true}（已安装）。
     *
     * @param version 待检测版本（如 {@code "2.3.3"}）
     * @param target  门槛版本（如 {@code "2.3.3"}）
     * @return {@code version >= target} 时返回 {@code true}
     */
    static boolean isVersionAtLeast(String version, String target) {
        if (StringUtils.isEmpty(version)) {
            return true;
        }
        String[] vParts = splitNumeric(version);
        String[] tParts = splitNumeric(target);
        int len = Math.max(vParts.length, tParts.length);
        for (int i = 0; i < len; i++) {
            int v = i < vParts.length ? parseNumber(vParts[i]) : 0;
            int t = i < tParts.length ? parseNumber(tParts[i]) : 0;
            if (v != t) {
                return v > t;
            }
        }
        return true;
    }

    private static String[] splitNumeric(String version) {
        return version.split("\\.");
    }

    private static int parseNumber(String part) {
        // 去掉非数字后缀（如 "3-beta"），保留前导数字段
        int i = 0;
        while (i < part.length() && Character.isDigit(part.charAt(i))) {
            i++;
        }
        if (i == 0) {
            return 0;
        }
        try {
            return Integer.parseInt(part.substring(0, i));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
