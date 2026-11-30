package com.github.tartaricacid.touhoulittlemaid.ai.service;

import com.github.tartaricacid.touhoulittlemaid.platform.config.IConfigValue;
import org.junit.Test;

import java.net.Proxy;
import java.net.URI;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class ConfigProxySelectorTest {
    @Test
    public void invalidPortsFallBackWithoutBreakingAiRequest() {
        for (String address : List.of("localhost:9999999999999999999", "localhost:65536", "localhost:0", ":8080")) {
            var config = new IConfigValue<String>() {
                public String get() { return address; }
                public void set(String value) { }
                public void save() { }
                public String getDefault() { return address; }
            };
            assertEquals(List.of(Proxy.NO_PROXY), new ConfigProxySelector(config).select(URI.create("https://example.com")));
        }
    }
}
