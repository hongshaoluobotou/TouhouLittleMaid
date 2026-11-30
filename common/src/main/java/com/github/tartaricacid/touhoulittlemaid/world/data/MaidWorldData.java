package com.github.tartaricacid.touhoulittlemaid.world.data;

import com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityTombstone;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Function;

public class MaidWorldData extends SavedData {
    private static final Codec<List<MaidInfo>> MAID_INFO_CODEC_LIST = MaidInfo.MAID_INFO_CODEC.listOf().xmap(Lists::newArrayList, Function.identity());
    private static final Codec<List<MaidInfo>> TOMBS_STONE_CODEC_LIST = MaidInfo.TOMBS_STONE_CODEC.listOf().xmap(Lists::newArrayList, Function.identity());

    public static final Codec<MaidWorldData> CODEC = RecordCodecBuilder.create(ins -> ins.group(
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, MAID_INFO_CODEC_LIST).xmap(Maps::newHashMap, Function.identity())
                    .fieldOf("MaidInfos").forGetter(o -> (HashMap<UUID, List<MaidInfo>>) o.infos),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, TOMBS_STONE_CODEC_LIST).xmap(Maps::newHashMap, Function.identity())
                    .fieldOf("MaidTombstones").forGetter(o -> (HashMap<UUID, List<MaidInfo>>) o.tombstones),
            // 曾经是单人档主的 UUID 集合。只从原版可信来源写入：
            // 当前 IntegratedServer 的 singleplayer profile，以及原版写入 level.dat 的 singleplayer_uuid。
            UUIDUtil.CODEC_SET.fieldOf("FormerHosts").orElseGet(HashSet::new).forGetter(o -> o.formerHosts),
            // 旧版本的 UUID→UUID 别名链，只用于读取旧存档并做一次性迁移；迁移后清空。
            // 读档时若存档无此字段（新世界），用空表兜底。
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.CODEC).xmap(Maps::newHashMap, Function.identity())
                    .fieldOf("OwnerAliases").orElseGet(Maps::newHashMap).forGetter(o -> (HashMap<UUID, UUID>) o.ownerAliases),
            Codec.BOOL.fieldOf("dirty").forGetter(SavedData::isDirty)
    ).apply(ins, (MaidWorldData::new)));

    private static final Identifier IDENTIFIER = IdentifierUtil.modLoc("world_data");
    private static final int MAX_LEGACY_ALIAS_CHAIN = 16;
    private final Map<UUID, List<MaidInfo>> infos;
    private final Map<UUID, List<MaidInfo>> tombstones;
    private final Set<UUID> formerHosts;
    private final Map<UUID, UUID> ownerAliases;

    private MaidWorldData(Map<UUID, List<MaidInfo>> infos, Map<UUID, List<MaidInfo>> tombstones,
                          Set<UUID> formerHosts, Map<UUID, UUID> ownerAliases, boolean dirty) {
        this.infos = infos;
        this.tombstones = tombstones;
        this.formerHosts = new HashSet<>(formerHosts);
        this.ownerAliases = ownerAliases;
        this.setDirty(dirty);
    }

    private MaidWorldData() {
        this.infos = Maps.newHashMap();
        this.tombstones = Maps.newHashMap();
        this.formerHosts = new HashSet<>();
        this.ownerAliases = Maps.newHashMap();
    }

    public static SavedDataType<@NotNull MaidWorldData> factory() {
        // 可能是 ENTITY_CHUNK 吧
        return new SavedDataType<@NotNull MaidWorldData>(IDENTIFIER, MaidWorldData::new, CODEC, DataFixTypes.ENTITY_CHUNK);
    }

    @Nullable
    public static MaidWorldData get(Level level) {
        if (level instanceof ServerLevel) {
            ServerLevel overWorld = level.getServer().getLevel(Level.OVERWORLD);
            if (overWorld == null) {
                return null;
            }
            SavedDataStorage storage = overWorld.getDataStorage();
            MaidWorldData data = storage.computeIfAbsent(MaidWorldData.factory());
            data.setDirty();
            return data;
        }
        return null;
    }

    public void addInfo(MaidInfo info) {
        UUID ownerId = info.ownerId();
        List<MaidInfo> maidInfos = this.infos.computeIfAbsent(ownerId, uuid -> Lists.newArrayList());
        maidInfos.add(info);
        this.setDirty();
    }

    //TODO : 这里先简单判null
    public void addInfo(EntityMaid maid) {
        String dimension = maid.level.dimension().identifier().toString();
        BlockPos chunkPos = maid.blockPosition();
        LivingEntity owner = maid.getOwner();
        if (owner == null) {
            return;
        }
        UUID ownerId = owner.getUUID();
        UUID maidId = maid.getUUID();
        long timestamp = System.currentTimeMillis();
        Component name = maid.getDisplayName();
        this.addInfo(new MaidInfo(dimension, chunkPos, ownerId, maidId, timestamp, name));
    }

    public void removeInfo(EntityMaid maid) {
        LivingEntity owner = maid.getOwner();
        if (owner == null) {
            return;
        }
        UUID ownerId = owner.getUUID();
        if (this.infos.containsKey(ownerId)) {
            UUID maidId = maid.getUUID();
            this.infos.get(ownerId).removeIf(info -> info.entityId().equals(maidId));
            this.setDirty();
        }
    }

    @Nullable
    public List<MaidInfo> getInfos(UUID owner) {
        return infos.get(owner);
    }

    @Nullable
    public List<MaidInfo> getPlayerMaidInfos(Player player) {
        return this.infos.get(player.getUUID());
    }

    public void addTombstones(MaidInfo info) {
        UUID ownerId = info.ownerId();
        List<MaidInfo> tombstoneInfos = this.tombstones.computeIfAbsent(ownerId, uuid -> Lists.newArrayList());
        tombstoneInfos.add(info);
        this.setDirty();
    }

    public void addTombstones(EntityMaid maid, EntityTombstone tombstone) {
        String dimension = maid.level.dimension().identifier().toString();
        BlockPos chunkPos = tombstone.blockPosition();
        LivingEntity owner = maid.getOwner();
        if (owner == null) {
            return;
        }
        UUID ownerId = owner.getUUID();
        UUID tombstoneId = tombstone.getUUID();
        long timestamp = System.currentTimeMillis();
        Component name = maid.getDisplayName();
        this.addTombstones(new MaidInfo(dimension, chunkPos, ownerId, tombstoneId, timestamp, name));
    }

    public void removeTombstones(EntityTombstone tombstone) {
        UUID ownerId = tombstone.getOwnerId();
        if (this.tombstones.containsKey(ownerId)) {
            UUID tombstoneId = tombstone.getUUID();
            this.tombstones.get(ownerId).removeIf(info -> info.entityId().equals(tombstoneId));
            this.setDirty();
        }
    }

    @Nullable
    public List<MaidInfo> getTombstones(UUID owner) {
        return tombstones.get(owner);
    }

    @Nullable
    public List<MaidInfo> getPlayerMaidTombstones(Player player) {
        return this.tombstones.get(player.getUUID());
    }

    /**
     * 离线单人改昵称后，将按 owner UUID 索引的条目从旧 UUID 迁移到新 UUID。
     *
     * <p>仅在检测到 owner 失配时由 {@code OwnerUuidRemapper} 调用。幂等：若旧 UUID 不存在则无操作。
     */
    public void remapOwnerUuid(UUID oldUuid, UUID newUuid) {
        if (oldUuid.equals(newUuid)) {
            return;
        }
        remapMapKey(this.infos, oldUuid, newUuid);
        remapMapKey(this.tombstones, oldUuid, newUuid);
    }

    private void remapMapKey(Map<UUID, List<MaidInfo>> map, UUID oldUuid, UUID newUuid) {
        List<MaidInfo> entries = map.remove(oldUuid);
        if (entries != null && !entries.isEmpty()) {
            List<MaidInfo> migrated = Lists.newArrayListWithCapacity(entries.size());
            for (MaidInfo info : entries) {
                if (oldUuid.equals(info.ownerId())) {
                    migrated.add(new MaidInfo(info.dimension(), info.chunkPos(), newUuid,
                            info.entityId(), info.timestamp(), info.name()));
                } else {
                    migrated.add(info);
                }
            }
            // 新身份可能已经有记录（例如改名前后分别生成过墓碑），迁移不能覆盖它们。
            map.computeIfAbsent(newUuid, uuid -> Lists.newArrayList()).addAll(migrated);
            setDirty();
        }
    }

    /**
     * 该 UUID 是否曾经是单人档主（当前身份由 {@code OwnerUuidRemapper} 单独校验）。
     */
    public boolean isFormerHost(UUID uuid) {
        return this.formerHosts.contains(uuid);
    }

    /**
     * 记录一个曾经的单人档主 UUID。只应由 {@code OwnerUuidRemapper} 从原版可信来源调用。
     *
     * @return 是否新增（已存在或为 {@code null} 时返回 {@code false}）
     */
    public boolean addFormerHost(@Nullable UUID uuid) {
        if (uuid == null || !this.formerHosts.add(uuid)) {
            return false;
        }
        this.setDirty();
        return true;
    }

    /**
     * 从历史档主集合中移除一个 UUID。切回旧账号时，当前身份必须从这里移除，
     * 否则读档时会把当前档主的女仆改写成别的历史身份。
     *
     * @return 是否确实移除
     */
    public boolean removeFormerHost(@Nullable UUID uuid) {
        if (uuid == null || !this.formerHosts.remove(uuid)) {
            return false;
        }
        this.setDirty();
        return true;
    }

    /**
     * 把旧版本的 {@code OwnerAliases}（formerUuid -> currentUuid 链）迁移为 {@code FormerHosts}。
     *
     * <p>旧链只保留解析终点等于当前档主或 level.dat 上一任档主的 key，
     * 后者覆盖升级同时改名的场景。其它终点视为假人 / 访客误触发的污染，直接丢弃。
     * 迁移完成后清空旧字段，之后不再读取别名链。
     */
    public void migrateLegacyOwnerAliases(UUID currentHost) {
        this.migrateLegacyOwnerAliases(currentHost, null);
    }

    public void migrateLegacyOwnerAliases(UUID currentHost, @Nullable UUID previousHost) {
        if (this.ownerAliases.isEmpty()) {
            return;
        }
        for (UUID former : new ArrayList<>(this.ownerAliases.keySet())) {
            UUID resolved = this.resolveLegacyAlias(former);
            // 升级同时改名时，合法旧链仍指向 level.dat 中的上一任档主。
            // 只接受这两个原版可信身份，不能接受任意链终点（假人污染）。
            if (resolved != null && (resolved.equals(currentHost) || resolved.equals(previousHost))
                    && !former.equals(currentHost)) {
                this.formerHosts.add(former);
            }
        }
        this.ownerAliases.clear();
        this.setDirty();
    }

    /**
     * 按旧版的链式规则解析一个 UUID。只用于迁移，遇到环或异常长的链时返回 {@code null}（视为污染丢弃）。
     */
    @Nullable
    private UUID resolveLegacyAlias(UUID formerUuid) {
        UUID next = this.ownerAliases.get(formerUuid);
        if (next == null) {
            return null;
        }
        Set<UUID> seen = new HashSet<>();
        for (int i = 0; i < MAX_LEGACY_ALIAS_CHAIN; i++) {
            if (!seen.add(next)) {
                return null;
            }
            UUID step = this.ownerAliases.get(next);
            if (step == null) {
                return next;
            }
            next = step;
        }
        return null;
    }
}
