package com.github.tartaricacid.touhoulittlemaid.network.message;

import com.github.tartaricacid.touhoulittlemaid.platform.Platform;

import com.github.tartaricacid.touhoulittlemaid.entity.data.AttackListData;
import com.github.tartaricacid.touhoulittlemaid.entity.misc.MonsterType;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import com.github.tartaricacid.touhoulittlemaid.platform.network.IPacketContext;

import java.util.HashMap;
import java.util.Map;

import static com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment.ATTACK_LIST;
import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

public record SetAttackListPackage(int entityId,
                                   Map<Identifier, MonsterType> attackGroups) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetAttackListPackage> TYPE = new CustomPacketPayload.Type<>(modLoc("set_attack_list"));
    public static final StreamCodec<ByteBuf, Map<Identifier, MonsterType>> LIST_STREAM_CODEC = ByteBufCodecs.map(HashMap::new,
            Identifier.STREAM_CODEC,
//#if MC<260400
            ByteBufCodecs.fromCodec(MonsterType.CODEC),
//#else
            ByteBufCodecs.fromCodec(MonsterType.CODEC, net.minecraft.nbt.NbtAccounter::defaultQuota),
//#endif
            65536
    );

    public static final StreamCodec<ByteBuf, SetAttackListPackage> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SetAttackListPackage::entityId,
            LIST_STREAM_CODEC, SetAttackListPackage::attackGroups,
            SetAttackListPackage::new
    );

    public static void handle(SetAttackListPackage message, IPacketContext context) {
        if (!context.isClientbound()) {
            context.enqueueWork(() -> {
                writeList(message, context.player());
            });
        }
    }

    private static void writeList(SetAttackListPackage message, Player sender) {
        Entity entity = sender.level.getEntity(message.entityId);
        if (entity instanceof EntityMaid maid && maid.isOwnedBy(sender)) {
            Platform.get().getAttachmentHelper().setData(maid, ATTACK_LIST, new AttackListData(message.attackGroups));
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
