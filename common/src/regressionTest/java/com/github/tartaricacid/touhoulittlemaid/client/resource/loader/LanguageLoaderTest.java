package com.github.tartaricacid.touhoulittlemaid.client.resource.loader;

import org.junit.Test;

import static org.junit.Assert.*;

public class LanguageLoaderTest {
    @Test
    public void invalidLanguageDoesNotPreventLoadingOtherEntries() throws Exception {
        var file = java.nio.file.Files.createTempFile("tlm-language", ".zip");
        try {
            try (var zip = new java.util.zip.ZipOutputStream(java.nio.file.Files.newOutputStream(file))) {
                zip.putNextEntry(new java.util.zip.ZipEntry("assets/my-pack/lang/zh_cn.json"));
                zip.write("{broken".getBytes(java.nio.charset.StandardCharsets.UTF_8));
                zip.closeEntry();
                zip.putNextEntry(new java.util.zip.ZipEntry("assets/my-pack/lang/en_us.json"));
                zip.write("{\"test.key\":\"value\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
                zip.closeEntry();
            }
            LanguageLoader.clear();
            try (var zip = new java.util.zip.ZipFile(file.toFile())) {
                LanguageLoader.readLanguageFiles(zip, java.util.List.of(
                        "assets/my-pack/lang/zh_cn.json", "assets/my-pack/lang/en_us.json"));
            }
            assertEquals("value", LanguageLoader.getLanguages("en_us").get("test.key"));
        } finally {
            LanguageLoader.clear();
            java.nio.file.Files.deleteIfExists(file);
        }
    }

    @Test
    public void acceptsValidHyphenatedNamespaces() {
        assertTrue(LanguageLoader.isLanguageFile("assets/my-maid_pack.2/lang/zh_cn.json"));
        assertTrue(LanguageLoader.isLanguageFile("assets/my-maid_pack.2/lang/en_us.lang"));
        assertFalse(LanguageLoader.isLanguageFile("assets/BadNamespace/lang/en_us.json"));
        assertFalse(LanguageLoader.isLanguageFile("assets/my-pack/lang/en_us.json.backup"));
    }
}
