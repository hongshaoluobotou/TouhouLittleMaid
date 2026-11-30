package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.data.ChatTokensAttachment;
import com.github.tartaricacid.touhoulittlemaid.data.MaidNumAttachment;
import com.github.tartaricacid.touhoulittlemaid.data.PowerAttachment;
import com.github.tartaricacid.touhoulittlemaid.entity.data.*;
import com.github.tartaricacid.touhoulittlemaid.platform.attachment.IAttachmentType;

/**
 * 附加数据类型注册。实际注册由各加载器在初始化阶段完成。
 */
public interface InitDataAttachment {
    // 玩家相关数据
    IAttachmentType<MaidNumAttachment> MAID_NUM = MaidNumAttachment.TYPE;
    IAttachmentType<PowerAttachment> POWER_NUM = PowerAttachment.TYPE;
    IAttachmentType<ChatTokensAttachment> CHAT_TOKENS = ChatTokensAttachment.TYPE;

    // 女仆相关数据

    // 模型和声音包 ID
    IAttachmentType<ProfileData> PROFILE = ProfileData.TYPE;
    // 饥饿值、好感度、经验和雷击状态
    IAttachmentType<StatsData> STATS = StatsData.TYPE;
    // 工作模式相关
    IAttachmentType<TaskData> TASK = TaskData.TYPE;
    // 动画状态相关
    IAttachmentType<AnimationData> ANIMATION = AnimationData.TYPE;
    // 女仆行为配置
    IAttachmentType<ConfigData> CONFIG = ConfigData.TYPE;
    // 攻击目标列表
    IAttachmentType<AttackListData> ATTACK_LIST = AttackListData.TYPE;
    // 背包类型
    IAttachmentType<BackpackData> BACKPACK = BackpackData.TYPE;
    // 对弈记录和当前对弈状态
    IAttachmentType<GameData> GAME = GameData.TYPE;
}
