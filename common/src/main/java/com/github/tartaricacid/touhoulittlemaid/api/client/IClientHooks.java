package com.github.tartaricacid.touhoulittlemaid.api.client;

import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

import java.util.Set;

/**
 * 公共代码需要的客户端能力集合。
 *
 * <p>公共侧（物品/实体等）在少数场景下需要读取客户端资源或创建渲染实体，
 * 但不能直接依赖客户端类，因此把这些能力抽成本接口，由各加载器的客户端实现并注册。
 */
public interface IClientHooks {
    /**
     * @return 空的客户端钩子，服务端与未注册时使用
     */
    static IClientHooks empty() {
        return EmptyClientHooks.INSTANCE;
    }

    /**
     * 创建椅子的渲染实体
     *
     * @return 无客户端实现时返回 {@code null}
     */
    default Object createChairAnimatable(EntityChair chair) {
        return null;
    }

    /**
     * 取得手办物品的显示名称
     *
     * @return 无客户端实现时返回 {@code null}
     */
    default Component getGarageKitName(ItemStack stack) {
        return null;
    }

    /**
     * 构造发送给 AI 的客户端聊天信息
     *
     * @return 无客户端实现时返回 {@code null}
     */
    default Object createChatClientInfo(com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid maid) {
        return null;
    }

    /**
     * @return 客户端是否按下了 Shift
     */
    default boolean isShiftDown() {
        return false;
    }

    /**
     * 重新加载客户端资源包
     */
    default void reloadClientPacks() {
    }

    /**
     * 创建聊天气泡渲染器
     *
     * @return 无客户端实现时返回 {@code null}
     */
    default Object createChatBubbleRenderer(
            com.github.tartaricacid.touhoulittlemaid.entity.chatbubble.IChatBubbleData data, Object position) {
        return null;
    }

    /**
     * 取得所有已加载的椅子模型 ID
     */
    default Set<String> getChairModelIds() {
        return Set.of();
    }

    /**
     * 取得椅子模型的乘坐高度
     */
    default float getChairMountedYOffset(String modelId) {
        return 0.0F;
    }

    /**
     * 取得椅子模型是否可骑乘
     */
    default boolean isChairRideable(String modelId) {
        return true;
    }

    /**
     * 取得椅子模型是否无重力
     */
    default boolean isChairNoGravity(String modelId) {
        return false;
    }

    /**
     * 取得椅子模型的显示名称
     *
     * @return 无客户端实现或模型不存在时返回 {@code null}
     */
    default String getChairModelName(String modelId) {
        return null;
    }

    /**
     * 打开仆从铃的设置界面
     */
    default void openServantBellScreen(com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid maid) {
    }

    /**
     * 取得所有已加载的女仆模型 ID
     */
    default Set<String> getMaidModelIds() {
        return Set.of();
    }

    /**
     * 取得指定女仆模型的牵绳挂点偏移（被拴时绳索的附着位置）。
     *
     * <p>偏移数据来自客户端加载的模型骨骼几何，服务端无此数据，故由客户端钩子实现；
     * 服务端或未注册时返回 {@code null}，调用方应回退到 {@link net.minecraft.world.entity.Entity#getLeashOffset()} 的默认值。
     *
     * @param modelId 女仆模型 ID
     * @return 牵绳挂点偏移，模型不存在或无数据时为 {@code null}
     */
    @Nullable
    default Vec3 getMaidLeashOffset(String modelId) {
        return null;
    }

    /**
     * 创建女仆饰品（Curios）界面的按钮
     *
     * @return 无实现时返回 {@code null}
     */
    default net.minecraft.client.gui.components.AbstractWidget createCuriosButton(
            com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid maid, int leftPos, int topPos) {
        return null;
    }

    /**
     * 服务端要求刷新饰品（Curios）界面页
     */
    default void curiosUpdatePage(int page) {
    }

    /**
     * 打开 Cloth Config 的配置界面
     */
    default void openClothConfigScreen() {
    }

    /**
     * 打开模组配置界面
     *
     * @param parent 返回时的父界面，可能为 {@code null}
     */
    default void openConfigScreen(net.minecraft.client.gui.screens.Screen parent) {
    }

    /**
     * 取得帕秋莉手册（Patchouli）图鉴书的物品栈，用于放入创造栏。
     *
     * <p>帕秋莉手册当前（MC 26.3）尚无可用构建，也未以编译期依赖接入本工程，因此由各加载器
     * 客户端实现经反射在运行时探测 Patchouli API；未安装或不支持时返回 {@link ItemStack#EMPTY}。
     *
     * @return 图鉴书物品栈，无可用实现时返回 {@link ItemStack#EMPTY}
     */
    default net.minecraft.world.item.ItemStack getPatchouliBookStack() {
        return net.minecraft.world.item.ItemStack.EMPTY;
    }

    /**
     * 判断饰品（Curios）兼容的界面是否可用
     */
    default boolean isCuriosScreenAvailable() {
        return false;
    }

    /**
     * 打开女仆的饰品（Curios）界面
     *
     * @return 是否成功打开
     */
    default boolean openCuriosScreen(com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid maid) {
        return false;
    }

    /**
     * 空实现
     */
    enum EmptyClientHooks implements IClientHooks {
        INSTANCE
    }
}
