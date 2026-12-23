package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz.client;

import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.gecko.GeckoMaidRenderData;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.render.built.GeoLocatorType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;

/** 装饰栏枪械的 Gecko 模型挂点。除手枪外的枪械共用长枪挂点。 */
public enum TaczHolster {
    PISTOL(new GeoLocatorType("PistolLocator")),
    RIFLE(new GeoLocatorType("RifleLocator"));

    private final GeoLocatorType locator;

    TaczHolster(GeoLocatorType locator) {
        this.locator = locator;
    }

    public static void registerLocators() {
        // 触发枚举初始化，必须早于 GeoLocatorType.freeze()。
    }

    public static void adjustBackItem(PoseStack pose) {
        pose.rotate(Axis.XP.rotationDegrees(180));
        pose.rotate(Axis.ZP.rotationDegrees(-35));
        pose.scale(0.6f, 0.6f, 0.6f);
    }

    /** 成功绘制时返回 true。背包占用背部或模型没有对应挂点时，由调用方按背部物品的位置绘制。 */
    public boolean submitAtLocator(EntityMaidRenderState state, GeckoMaidRenderData data,
                                   PoseStack pose, SubmitNodeCollector collector) {
        if (state.showBackpack && state.hasBackpack || data.modelState.locatorGroupSize(locator) == 0) {
            return false;
        }
        data.modelState.visitLocatorGroup(locator, pose, transform -> {
            if (this == PISTOL) {
                transform.translate(0, -0.125, 0);
                transform.rotate(Axis.YP.rotationDegrees(-90));
                transform.rotate(Axis.ZP.rotationDegrees(90));
            } else {
                transform.rotate(Axis.YP.rotationDegrees(-180));
            }
            transform.scale(0.65f, 0.65f, 0.65f);
            TaczGunRenderer.submit(state, state.backItem, transform, collector);
        });
        return true;
    }
}
