package com.github.tartaricacid.touhoulittlemaid.entity.info;

import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.ChairModelInfo;
import com.github.tartaricacid.touhoulittlemaid.client.resource.pojo.CustomModelPack;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid.LOGGER;

/**
 * 读取模型包中的 {@code maid_chair.json}，填充 {@link ServerCustomPackLoader#SERVER_CHAIR_MODELS}。
 *
 * <p>与 {@link ServerMaidModelPackLoader} 对称：女仆模型进 {@code SERVER_MAID_MODELS}，
 * 椅子模型进 {@code SERVER_CHAIR_MODELS}。上游把两者写在同一份
 * {@code ServerCustomPackLoader} 里，这里按现有结构拆成独立类。
 */
final class ServerChairModelPackLoader {
    private static final Marker MARKER = MarkerManager.getMarker("ServerChairModelPackLoader");

    static void load(Path rootPath, String domain) {
        File file = rootPath.resolve("assets")
                .resolve(domain)
                .resolve(ServerCustomPackLoader.SERVER_CHAIR_MODELS.getJsonFileName())
                .toFile();

        if (!file.isFile()) {
            return;
        }

        try (InputStream stream = Files.newInputStream(file.toPath())) {
            load(stream, domain, file.getPath());
        } catch (IOException e) {
            LOGGER.warn(MARKER, "Failed to load chair model pack in domain {}", domain, e);
        } catch (JsonSyntaxException e) {
            LOGGER.warn(MARKER, "Fail to parse chair model pack in domain {}", domain, e);
        }
    }

    static void load(ZipFile zipFile, String domain) {
        String path = "assets/%s/%s".formatted(domain, ServerCustomPackLoader.SERVER_CHAIR_MODELS.getJsonFileName());
        ZipEntry entry = zipFile.getEntry(path);
        if (entry == null) {
            return;
        }

        try (InputStream stream = zipFile.getInputStream(entry)) {
            load(stream, domain, zipFile.getName());
        } catch (IOException e) {
            LOGGER.warn(MARKER, "Failed to load chair model pack in domain {}", domain, e);
        } catch (JsonSyntaxException e) {
            LOGGER.warn(MARKER, "Fail to parse chair model pack in domain {}", domain, e);
        }
    }

    private static void load(InputStream stream, String domain, String sourceName) {
        LOGGER.debug(MARKER, "Touhou little maid mod's chair model is loading...");

        CustomModelPack<ChairModelInfo> pack = ServerCustomPackLoader.GSON.fromJson(
                new InputStreamReader(stream, StandardCharsets.UTF_8),
                new TypeToken<CustomModelPack<ChairModelInfo>>() {
                }.getType());

        if (pack == null) {
            LOGGER.warn(MARKER, "Chair model pack in domain {} is null, file is {}", domain, sourceName);
            return;
        }

        pack.decorate(domain);

        for (ChairModelInfo chairModelInfo : pack.getModelList()) {
            String id = chairModelInfo.getModelId().toString();
            ServerCustomPackLoader.SERVER_CHAIR_MODELS.putInfo(id, chairModelInfo);
            LOGGER.debug(MARKER, "Loaded chair model info: {}", id);
        }

        LOGGER.debug(MARKER, "Touhou little maid mod's chair model is loaded");
    }
}
