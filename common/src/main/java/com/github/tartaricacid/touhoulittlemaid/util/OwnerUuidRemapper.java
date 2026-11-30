package com.github.tartaricacid.touhoulittlemaid.util;

import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityBroom;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityTombstone;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.item.AbstractStoreMaidItem;
import com.github.tartaricacid.touhoulittlemaid.world.data.MaidWorldData;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.authlib.GameProfile;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

/**
 * 单人档主 UUID 变化后的 owner 引用迁移。
 *
 * <p>离线单人模式下玩家 UUID 由用户名派生，改昵称或切换在线 / 离线身份后，存档里
 * 女仆 / 扫把 / 椅子 / 墓碑 / 存储物品等 owner 引用（UUID 形式）会指向旧身份，无法再解析出
 * 玩家实体，于是 {@code getOwner()} 返回 null、{@code isOwnedBy(player)} 失败，导致开背包
 * GUI、配置包校验等一串身份判定失效。
 *
 * <p>身份判定只用原版自己的单一可信来源：{@link MinecraftServer#getSingleplayerProfile()}。
 * IntegratedServer 构造时由客户端 GameProfile 写入该值，level.dat 的 {@code singleplayer_uuid}
 * 也由它生成。假人（carpet 等）与局域网访客的 UUID 不可能等于它，因此不需要识别具体假人模组，
 * 也不会被同名假人绕过。
 *
 * <p>持久化的是"曾经是档主"的 UUID 集合（{@code MaidWorldData#FormerHosts}），而不是
 * UUID→UUID 的别名链。解析时目标固定为当前档主，不做链式跳转：没有环、没有回退失效，
 * 也不会把女仆划给某个历史身份。集合只从 {@code getSingleplayerProfile()} 和原版写入
 * level.dat 的 {@code singleplayer_uuid} 两个可信来源写入。
 */
public final class OwnerUuidRemapper {
    private static final Logger LOGGER = LogManager.getLogger(OwnerUuidRemapper.class);
    /**
     * 登录时按进度发放的一次性奖励。进度按 UUID 存档，改名后必须随身份迁移，
     * 否则新 UUID 会再次完成进度并重复发放。
     */
    private static final List<Identifier> FIRST_JOIN_REWARDS = List.of(
            IdentifierUtil.modLoc("give_smart_slab"),
            IdentifierUtil.modLoc("grant_patchouli_book"));

    private OwnerUuidRemapper() {
    }

    /**
     * 玩家登录时调用。仅当登录者 UUID 等于单人档主 profile UUID 时，才把世界里指向上一任档主的
     * owner 引用迁移到当前身份，并顺手清理旧版本留下的别名链。
     *
     * @param server 当前服务端
     * @param player 刚登录的玩家
     */
    public static void remapOnLogin(MinecraftServer server, ServerPlayer player) {
        // 仅在单人（含开放到局域网的 IntegratedServer）下处理
        if (!server.isSingleplayer()) {
            return;
        }
        // 只有单人档的真正主人才能触发：carpet 等模组的假人、局域网访客也会走到这里，
        // 若放行会用他们的 UUID 覆盖世界内所有女仆 / 扫把 / 椅子 / 墓碑的主人。
        // 这里刻意不按“是否假人”判定（各假人模组实现不同），而是直接比对原版唯一的
        // 档主身份来源 singleplayer profile 的 UUID；假人与访客天然不等。
        GameProfile profile = server.getSingleplayerProfile();
        if (profile == null || !player.getUUID().equals(profile.id())) {
            return;
        }
        ServerLevel overWorld = server.getLevel(Level.OVERWORLD);
        if (overWorld == null) {
            return;
        }
        MaidWorldData data = MaidWorldData.get(overWorld);
        if (data == null) {
            return;
        }

        UUID newUuid = profile.id();
        UUID oldUuid = server.getWorldData().getSinglePlayerUUID();
        // 旧版本 UUID→UUID 别名链的一次性迁移。只保留终点等于当前/上一任档主的历史身份，
        // 其余（假人 / 访客误触发的污染链）丢弃。即使本次没有改名也必须执行，
        // 否则旧存档里的脏链会一直被实体读档路径消费。
        data.migrateLegacyOwnerAliases(newUuid, oldUuid);
        // 当前身份不是"曾经的身份"：切回旧账号时必须先把自己从集合移除，
        // 否则读档时会把当前档主的女仆改写成别的历史身份。
        data.removeFormerHost(newUuid);

        if (oldUuid == null || oldUuid.equals(newUuid)) {
            return;
        }
        LOGGER.info("Detected singleplayer owner change ({} -> {}), remapping maid owner references",
                oldUuid, newUuid);
        remapEntities(server, oldUuid, newUuid);
        remapWorldData(server, oldUuid, newUuid);
        remapPlayerItems(player, oldUuid, newUuid);
        migrateFirstJoinRewards(server, player, oldUuid);
        // 原版写入 level.dat 的 singleplayer_uuid 只会是真实档主的 UUID，可作为可信来源；
        // 持久化后供未加载区块的女仆在实体读档时做懒重映射，以及
        // MaidFollowOwnerVehicleTask 的单人兜底判定"档主的旧身份"。
        // 仅在首次写入时提示一次，避免登录后尚未存档就重进时反复刷屏。
        if (data.addFormerHost(oldUuid)) {
            player.sendSystemMessage(Component.translatable(
                    "message.touhou_little_maid.owner_changed"));
        }
    }

    /**
     * 把旧身份已完成的一次性进服奖励进度继承到新身份。
     *
     * <p>原版进度按 UUID 存档。改名后新 UUID 没有任何进度，登录期的
     * {@code give_smart_slab_config} / {@code give_patchouli_book_config} 触发器会再次完成进度、
     * 再次执行 {@code AdvancementRewards}，表现为每改一次名就多一个魂符。
     *
     * <p>这里只迁移这两个奖励进度：直接置为完成，不经过 {@code award}，因此不会二次发奖；
     * 其它进度仍保持原版「改名不继承」的行为。
     */
    private static void migrateFirstJoinRewards(MinecraftServer server, ServerPlayer player, UUID oldUuid) {
        Path oldFile = server.getWorldPath(LevelResource.PLAYER_ADVANCEMENTS_DIR).resolve(oldUuid + ".json");
        if (!Files.isRegularFile(oldFile)) {
            return;
        }
        JsonObject oldProgress;
        boolean migrated = false;
        try (Reader reader = Files.newBufferedReader(oldFile, StandardCharsets.UTF_8)) {
            JsonElement json = StrictJsonParser.parse(reader);
            if (!json.isJsonObject()) {
                return;
            }
            oldProgress = json.getAsJsonObject();
        } catch (IOException | JsonParseException e) {
            LOGGER.warn("Failed to read advancements of former singleplayer owner {} from {}", oldUuid, oldFile, e);
            return;
        }

        for (Identifier id : FIRST_JOIN_REWARDS) {
            if (!isAdvancementDone(oldProgress.get(id.toString()))) {
                continue;
            }
            AdvancementHolder holder = server.getAdvancements().get(id);
            if (holder == null) {
                continue;
            }
            AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
            for (String criterion : holder.value().criteria().keySet()) {
                progress.grantProgress(criterion);
            }
            migrated = true;
        }
        // 立刻落盘：即使改名这次会话异常退出，下次登录也不会因为新 UUID 进度为空而再次发奖。
        if (migrated) {
            player.getAdvancements().save();
        }
    }

    /**
     * 判定旧进度文件中的某条进度是否已完成。{@code AdvancementProgress.CODEC} 的 {@code done}
     * 字段缺省为 {@code true}，因此只认显式的 {@code false}。
     */
    private static boolean isAdvancementDone(@Nullable JsonElement entry) {
        if (entry == null || !entry.isJsonObject()) {
            return false;
        }
        JsonElement done = entry.getAsJsonObject().get("done");
        if (done == null || done.isJsonNull()) {
            return true;
        }
        return done.isJsonPrimitive() && done.getAsBoolean();
    }

    /**
     * 解析一个历史 owner UUID 对应的当前档主 UUID。查不到时返回 null。
     *
     * <p>只做集合命中：该 UUID 必须是 {@link MaidWorldData} 里记录的"曾经档主"，
     * 目标永远是当前 {@code singleplayerProfile} 的 UUID，不做链式跳转。
     *
     * <p>用于 {@code MaidFollowOwnerVehicleTask} 的单人兜底，以及未加载区块实体的读档懒重映射。
     */
    @Nullable
    public static UUID resolveFormerOwner(MinecraftServer server, UUID formerUuid) {
        if (!server.isSingleplayer()) {
            return null;
        }
        GameProfile profile = server.getSingleplayerProfile();
        if (profile == null) {
            return null;
        }
        UUID current = profile.id();
        if (current.equals(formerUuid)) {
            return null;
        }
        ServerLevel overWorld = server.getLevel(Level.OVERWORLD);
        if (overWorld == null) {
            return null;
        }
        MaidWorldData data = MaidWorldData.get(overWorld);
        if (data == null) {
            return null;
        }
        return data.isFormerHost(formerUuid) ? current : null;
    }

    /**
     * 实体从存档读档时（含未加载区块的女仆）的懒重映射：若其实体/物品里的 owner 引用指向
     * 某个"曾经档主"的 UUID，则就地改写为当前档主 UUID。
     *
     * <p>这是对 {@link #remapOnLogin} 只扫已加载实体的补充，覆盖"改名时女仆身处未加载区块、登录时未被扫到"
     * 的孤儿场景，避免其 owner 引用永远失联。仅在单人下生效，局域网/专用服务器直接跳过。
     *
     * <p>调用方：各实体 {@code readAdditionalSaveData} 末尾。幂等：已指向当前档主或不在
     * {@code FormerHosts} 中时为空操作。
     */
    public static void remapEntityOnLoad(Entity entity) {
        var server = entity.level().getServer();
        if (server == null || !server.isSingleplayer()) {
            return;
        }
        if (entity instanceof EntityMaid maid) {
            remapTamableFromAlias(server, maid);
        } else if (entity instanceof EntityBroom broom) {
            remapReferenceHolderFromAlias(server, broom::getOwnerReference, broom::setOwnerReference);
        } else if (entity instanceof EntityChair chair) {
            remapReferenceHolderFromAlias(server, chair::getOwnerReference, chair::setOwnerReference);
        } else if (entity instanceof EntityTombstone tombstone) {
            UUID id = tombstone.getOwnerId();
            if (id != null) {
                UUID current = resolveFormerOwner(server, id);
                if (current != null && !current.equals(id)) {
                    tombstone.setOwnerId(current);
                }
            }
        }
    }

    private static void remapTamableFromAlias(MinecraftServer server, EntityMaid maid) {
        var reference = maid.getOwnerReference();
        if (reference == null) {
            return;
        }
        UUID current = resolveFormerOwner(server, reference.getUUID());
        if (current != null && !current.equals(reference.getUUID())) {
            maid.setOwnerReference(net.minecraft.world.entity.EntityReference.of(current));
        }
    }

    private static void remapReferenceHolderFromAlias(
            MinecraftServer server,
            java.util.function.Supplier<net.minecraft.world.entity.EntityReference<net.minecraft.world.entity.LivingEntity>> getter,
            java.util.function.Consumer<net.minecraft.world.entity.EntityReference<net.minecraft.world.entity.LivingEntity>> setter) {
        var reference = getter.get();
        if (reference == null) {
            return;
        }
        UUID current = resolveFormerOwner(server, reference.getUUID());
        if (current != null && !current.equals(reference.getUUID())) {
            setter.accept(net.minecraft.world.entity.EntityReference.of(current));
        }
    }

    private static void remapEntities(MinecraftServer server, UUID oldUuid, UUID newUuid) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof EntityMaid maid) {
                    remapTamable(maid, oldUuid, newUuid);
                } else if (entity instanceof EntityBroom broom) {
                    remapReferenceHolder(broom::getOwnerReference, broom::setOwnerReference, oldUuid, newUuid);
                } else if (entity instanceof EntityChair chair) {
                    remapReferenceHolder(chair::getOwnerReference, chair::setOwnerReference, oldUuid, newUuid);
                } else if (entity instanceof EntityTombstone tombstone) {
                    if (oldUuid.equals(tombstone.getOwnerId())) {
                        tombstone.setOwnerId(newUuid);
                    }
                }
            }
        }
    }

    /**
     * 改写 {@code TamableAnimal} 的 owner 引用（EntityMaid 继承自它）。owner 引用为 null 或已指向
     * 新 UUID 时跳过。
     */
    private static void remapTamable(EntityMaid maid, UUID oldUuid, UUID newUuid) {
        var reference = maid.getOwnerReference();
        if (reference == null) {
            return;
        }
        if (oldUuid.equals(reference.getUUID())) {
            maid.setOwnerReference(net.minecraft.world.entity.EntityReference.of(newUuid));
        }
    }

    private static void remapReferenceHolder(
            java.util.function.Supplier<net.minecraft.world.entity.EntityReference<net.minecraft.world.entity.LivingEntity>> getter,
            java.util.function.Consumer<net.minecraft.world.entity.EntityReference<net.minecraft.world.entity.LivingEntity>> setter,
            UUID oldUuid, UUID newUuid) {
        var reference = getter.get();
        if (reference == null) {
            return;
        }
        if (oldUuid.equals(reference.getUUID())) {
            setter.accept(net.minecraft.world.entity.EntityReference.of(newUuid));
        }
    }

    /**
     * 改写 {@link MaidWorldData} 中按 owner UUID 索引的条目。该数据本身在女仆加载 / 卸载时维护，
     * 改名后 U_A 索引的条目对 U_B 玩家不可见，故需要一并迁移。
     */
    private static void remapWorldData(MinecraftServer server, UUID oldUuid, UUID newUuid) {
        ServerLevel overWorld = server.getLevel(net.minecraft.world.level.Level.OVERWORLD);
        if (overWorld == null) {
            return;
        }
        MaidWorldData data = MaidWorldData.get(overWorld);
        if (data == null) {
            return;
        }
        data.remapOwnerUuid(oldUuid, newUuid);
    }

    /**
     * 改写玩家背包与末影箱中的存储类物品（手办 / 照片 / 胶片等）内的 owner UUID。注意末影箱仅
     * 在单人场景下随玩家数据一并加载，故迁移时一并处理。
     */
    private static void remapPlayerItems(ServerPlayer player, UUID oldUuid, UUID newUuid) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (AbstractStoreMaidItem.remapOwnerUuid(stack, oldUuid, newUuid)) {
                player.getInventory().setItem(i, stack);
            }
        }
        var enderChest = player.getEnderChestInventory();
        for (int i = 0; i < enderChest.getContainerSize(); i++) {
            ItemStack stack = enderChest.getItem(i);
            if (AbstractStoreMaidItem.remapOwnerUuid(stack, oldUuid, newUuid)) {
                enderChest.setItem(i, stack);
            }
        }
    }
}
