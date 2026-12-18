package com.github.tartaricacid.touhoulittlemaid.client.init;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.client.animation.gecko.AnimationRegister;
import com.github.tartaricacid.touhoulittlemaid.client.animation.special.HardcodedAnimation;
import com.github.tartaricacid.touhoulittlemaid.client.download.InfoGetManager;
import com.github.tartaricacid.touhoulittlemaid.client.event.ShowOptifineScreen;
import com.github.tartaricacid.touhoulittlemaid.client.overlay.BroomTipsOverlay;
import com.github.tartaricacid.touhoulittlemaid.client.overlay.MaidTipsOverlay;
import com.github.tartaricacid.touhoulittlemaid.client.overlay.ShowPowerOverlay;
import com.github.tartaricacid.touhoulittlemaid.compat.embeddium.EmbeddiumCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.immersivemelodies.client.ImmersiveMelodiesCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.iris.IrisCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.patpat.PatPatCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.ponder.PonderCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.simplehats.SimpleHatsCompat;
import com.github.tartaricacid.touhoulittlemaid.compat.sodium.SodiumCompat;
import com.github.tartaricacid.touhoulittlemaid.neoforge.compat.NeoForgeIrisCompat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
//#if MC>=260400
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
//#else
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
//#endif

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;
//#if MC>=260400
import static net.neoforged.neoforge.client.gui.VanillaHudLayers.CROSSHAIR;
import static net.neoforged.neoforge.client.gui.VanillaHudLayers.HOTBAR;
//#else
import static net.neoforged.neoforge.client.gui.VanillaGuiLayers.CROSSHAIR;
import static net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR;
//#endif

@EventBusSubscriber(value = Dist.CLIENT, modid = TouhouLittleMaid.MOD_ID)
public class ClientSetupEvent {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(AnimationRegister::registerAnimationState);
        event.enqueueWork(MaidTipsOverlay::init);
        event.enqueueWork(ShowOptifineScreen::checkOptifineIsLoaded);
        // 为 Legacy 模型强制塞入游泳/三叉戟动画（Fabric 端在 onInitializeClient 里调用，此前 NeoForge 端漏接）
        event.enqueueWork(HardcodedAnimation::register);
        // 拉取并加载模型/声音包下载信息（info.json）。FMLClientSetupEvent 在 Minecraft 实例就绪后触发，
        // 此时调用 InfoGetManager.onClientSetup() 与 Fabric 端 onInitializeClient 的时机等价。
        // 此前漏接此调用，导致 NeoForge 端 DOWNLOAD_INFO_LIST_ALL 永远为空、下载列表显示「网络好像出了问题」。
        event.enqueueWork(InfoGetManager::onClientSetup);

        NeoForgeIrisCompat.register();

        // 客户端兼容
        SimpleHatsCompat.init();
        ImmersiveMelodiesCompat.init();
        SodiumCompat.init();
        EmbeddiumCompat.init();
        IrisCompat.init();
        PatPatCompat.init();
        event.enqueueWork(PonderCompat::register);
    }

    @SubscribeEvent
    //#if MC>=260400
    public static void onRegisterHudLayers(RegisterHudLayersEvent event) {
    //#else
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
    //#endif
        event.registerAbove(CROSSHAIR, modLoc("tlm_maid_tips"), new MaidTipsOverlay()::render);
        event.registerAbove(CROSSHAIR, modLoc("tlm_broom_tips"), new BroomTipsOverlay()::render);
        event.registerAbove(HOTBAR, modLoc("tlm_show_power"), new ShowPowerOverlay()::render);
    }
}