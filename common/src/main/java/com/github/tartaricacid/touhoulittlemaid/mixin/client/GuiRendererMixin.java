package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.cache.CacheScreen;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.MaidGuiPreviewRotation;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.EntityMaidRenderState;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.state.ModelType;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * GUI 渲染管线上的两处接入：
 *
 * <ul>
 *   <li>{@link #onGuiRendered}：26.3 的 GUI 是延迟提取 + 提交模式，{@code render()} 结束时屏幕
 *       （含缓存屏幕绘制的模型）才真正写进主渲染目标，此时触发截图请求才能拿到当前帧像素。</li>
 *   <li>{@link #tlm$applyYsmPreviewRotations}：OpenYSM 的 YSM 渲染读取实体自身的
 *       {@code yBodyRot}/{@code yHeadRot}/{@code xRot}，而 GUI 预览的朝向只写在 render state 上。
 *       这里在整段 PiP 渲染前后统一同步/恢复这些字段，使 YSM 模型预览正面朝向屏幕。
 *       该接入点同时覆盖原版 {@code GuiEntityRenderer} 与 YSM 自定义的
 *       {@code YsmPreviewRenderState} 渲染器（两者都会经过 {@code renderState} 的 PiP 集合）。</li>
 * </ul>
 */
@Mixin(GuiRenderer.class)
public class GuiRendererMixin {
    @Shadow
    @Final
    private GuiRenderState renderState;
    @Unique
    private static final ThreadLocal<List<EntityMaid>> TLM_PREVIEW_MAIDS = new ThreadLocal<>();
    @Unique
    private static final ThreadLocal<List<float[]>> TLM_PREVIEW_ROTATIONS = new ThreadLocal<>();
    @Unique
    private static volatile Method TLM_YSM_PIP_RENDER_STATE;

    @Inject(method = "render()V", at = @At("RETURN"), remap = false)
    private void onGuiRendered(CallbackInfo ci) {
        CacheScreen.onGuiFrameSubmitted();
    }

    @Inject(method = "preparePictureInPicture", at = @At("HEAD"), remap = false)
    private void tlm$applyYsmPreviewRotations(CallbackInfo ci) {
        List<EntityMaid> maids = tlm$previewMaids();
        List<float[]> rotations = tlm$previewRotations();
        maids.clear();
        rotations.clear();
        this.renderState.forEachPictureInPicture(pipState -> {
            EntityRenderState state = tlm$previewRenderState(pipState);
            if (!(state instanceof EntityMaidRenderState maidState) || maidState.modelType != ModelType.YSM) {
                return;
            }
            EntityMaid maid = tlm$resolveMaid(maidState);
            if (maid == null) {
                return;
            }
            maids.add(maid);
            rotations.add(MaidGuiPreviewRotation.save(maid));
            MaidGuiPreviewRotation.apply(maid, maidState);
        });
    }

    @Inject(method = "preparePictureInPicture", at = @At("RETURN"), remap = false)
    private void tlm$restoreYsmPreviewRotations(CallbackInfo ci) {
        List<EntityMaid> maids = tlm$previewMaids();
        List<float[]> rotations = tlm$previewRotations();
        // 倒序恢复，同一女仆一帧内多次提交时也能回到最初的朝向
        for (int i = maids.size() - 1; i >= 0; i--) {
            MaidGuiPreviewRotation.restore(maids.get(i), rotations.get(i));
        }
        maids.clear();
        rotations.clear();
    }

    @Unique
    private static List<EntityMaid> tlm$previewMaids() {
        List<EntityMaid> list = TLM_PREVIEW_MAIDS.get();
        if (list == null) {
            list = new ArrayList<>();
            TLM_PREVIEW_MAIDS.set(list);
        }
        return list;
    }

    @Unique
    private static List<float[]> tlm$previewRotations() {
        List<float[]> list = TLM_PREVIEW_ROTATIONS.get();
        if (list == null) {
            list = new ArrayList<>();
            TLM_PREVIEW_ROTATIONS.set(list);
        }
        return list;
    }

    /**
     * 从 PiP state 中取出 {@link EntityRenderState}。原版 {@code GuiEntityRenderState} 直接可取；
     * YSM 的 {@code YsmPreviewRenderState} 是带 {@code renderState()} 访问器的 record，用反射读取
     * 以避免对 OpenYSM 产生编译期依赖。
     */
    @Unique
    private static EntityRenderState tlm$previewRenderState(PictureInPictureRenderState pipState) {
        if (pipState instanceof GuiEntityRenderState gui) {
            return gui.renderState();
        }
        if (!"YsmPreviewRenderState".equals(pipState.getClass().getSimpleName())) {
            return null;
        }
        try {
            Method accessor = TLM_YSM_PIP_RENDER_STATE;
            if (accessor == null) {
                accessor = pipState.getClass().getMethod("renderState");
                TLM_YSM_PIP_RENDER_STATE = accessor;
            }
            return accessor.invoke(pipState) instanceof EntityRenderState state ? state : null;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    @Unique
    private static EntityMaid tlm$resolveMaid(EntityMaidRenderState state) {
        Level level = Minecraft.getInstance().level;
        return level != null && level.getEntity(state.maidEntityId) instanceof EntityMaid maid ? maid : null;
    }
}
