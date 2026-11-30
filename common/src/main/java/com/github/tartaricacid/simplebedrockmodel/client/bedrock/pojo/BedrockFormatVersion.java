package com.github.tartaricacid.simplebedrockmodel.client.bedrock.pojo;

/**
 * 基岩版模型格式版本的简单比较工具。
 *
 * <p>原先依赖 Maven 的 {@code VersionRange}，但那属于 NeoForge 运行期才提供的库；
 * 这里只实现模型读取需要的“1.x.y 版本号比较”。
 */
public final class BedrockFormatVersion implements Comparable<BedrockFormatVersion> {
    private final int[] parts;

    private BedrockFormatVersion(int[] parts) {
        this.parts = parts;
    }

    /**
     * 解析形如 {@code 1.12.0} 的版本号；无法解析的片段按 0 处理
     */
    public static BedrockFormatVersion parse(String version) {
        if (version == null || version.isBlank()) {
            return new BedrockFormatVersion(new int[]{0, 0, 0});
        }
        String cleaned = version.trim();
        // 去掉可能存在的 "v" 前缀与后缀
        int dash = cleaned.indexOf('-');
        if (dash > 0) {
            cleaned = cleaned.substring(0, dash);
        }
        String[] raw = cleaned.split("\\.");
        int[] parts = new int[Math.max(raw.length, 3)];
        for (int i = 0; i < parts.length; i++) {
            if (i >= raw.length) {
                parts[i] = 0;
                continue;
            }
            try {
                parts[i] = Integer.parseInt(raw[i].replaceAll("[^0-9]", ""));
            } catch (NumberFormatException e) {
                parts[i] = 0;
            }
        }
        return new BedrockFormatVersion(parts);
    }

    /**
     * @param min 版本区间下限，包含
     * @param max 版本区间上限，{@code null} 表示不设上限
     */
    public boolean isInRange(BedrockFormatVersion min, BedrockFormatVersion max) {
        if (compareTo(min) < 0) {
            return false;
        }
        return max == null || compareTo(max) <= 0;
    }

    @Override
    public int compareTo(BedrockFormatVersion other) {
        int length = Math.max(this.parts.length, other.parts.length);
        for (int i = 0; i < length; i++) {
            int a = i < this.parts.length ? this.parts[i] : 0;
            int b = i < other.parts.length ? other.parts[i] : 0;
            if (a != b) {
                return Integer.compare(a, b);
            }
        }
        return 0;
    }
}
