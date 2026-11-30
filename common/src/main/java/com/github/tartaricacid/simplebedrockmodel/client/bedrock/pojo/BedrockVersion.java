package com.github.tartaricacid.simplebedrockmodel.client.bedrock.pojo;


import com.github.tartaricacid.simplebedrockmodel.SimpleBedrockModel;

public enum BedrockVersion {
    /**
     * 旧版本基岩版模型，仅限 1.10.0
     */
    LEGACY("[1.10.0]"),
    /**
     * 新版本基岩版模型，往后的 1.14.0，1.16.0 1.21.0 通通用此版本读取
     */
    NEW("[1.12.0,)");

    private final String version;

    BedrockVersion(String version) {
        this.version = version;
    }

    public static boolean isNewVersion(BedrockModelPOJO bedrockModel) {
        return BedrockFormatVersion.parse(bedrockModel.getFormatVersion())
                .isInRange(BedrockFormatVersion.parse("1.12.0"), null);
    }

    public static boolean isLegacyVersion(BedrockModelPOJO bedrockModel) {
        return BedrockFormatVersion.parse(bedrockModel.getFormatVersion())
                .isInRange(BedrockFormatVersion.parse("1.10.0"), BedrockFormatVersion.parse("1.10.0"));
    }

    /**
     * @throws IllegalArgumentException 无法识别的版本
     */
    public static BedrockVersion getVersion(BedrockModelPOJO pojo) {
        if (isNewVersion(pojo)) {
            return NEW;
        } else if (isLegacyVersion(pojo)) {
            return LEGACY;
        }
        SimpleBedrockModel.LOGGER.error("Invalid version for model: {}", pojo.getFormatVersion());
        return NEW;
    }
}
