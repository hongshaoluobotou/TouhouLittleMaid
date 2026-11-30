package com.github.tartaricacid.touhoulittlemaid.ai.service;

/**
 * AI 站点编辑界面的布局标记接口。
 *
 * <p>布局内容依赖客户端 GUI，因此接口本身只作为标记使用；实际实现位于各加载器的客户端模块，
 * 并由客户端按站点 ID 解析（见各加载器的布局查找表）。
 */
public interface ISiteFormLayout {
}
