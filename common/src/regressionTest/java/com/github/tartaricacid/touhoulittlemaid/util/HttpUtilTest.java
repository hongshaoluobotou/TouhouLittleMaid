package com.github.tartaricacid.touhoulittlemaid.util;

import org.junit.Test;

import java.net.InetAddress;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class HttpUtilTest {
    @Test
    public void rejectsTruncatedResponse() throws Exception {
        var file = Files.createTempFile("tlm-download-truncated", ".txt");
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Thread responder = new Thread(() -> {
                try (var socket = server.accept()) {
                    var reader = new java.io.BufferedReader(new java.io.InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
                    while (!reader.readLine().isEmpty()) {
                    }
                    socket.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 10\r\nConnection: close\r\n\r\nshort".getBytes(StandardCharsets.US_ASCII));
                    socket.getOutputStream().flush();
                } catch (Exception e) {
                    throw new AssertionError(e);
                }
            });
            responder.setDaemon(true);
            responder.start();
            var url = URI.create("http://localhost:" + server.getLocalPort() + "/file").toURL();
            try {
                HttpUtil.downloadTo(file.toFile(), url, Map.of(), 1024, null, Proxy.NO_PROXY).get(10, TimeUnit.SECONDS);
                fail("Truncated download reported success");
            } catch (java.util.concurrent.ExecutionException expected) {
                assertTrue(expected.getCause() instanceof java.io.IOException);
            }
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    public void replacesStaleCacheEvenWhenContentLengthMatches() throws Exception {
        var file = Files.createTempFile("tlm-download-test", ".txt");
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            Files.writeString(file, "old");
            Thread responder = new Thread(() -> {
                try (var socket = server.accept()) {
                    var reader = new java.io.BufferedReader(new java.io.InputStreamReader(socket.getInputStream(), StandardCharsets.US_ASCII));
                    while (!reader.readLine().isEmpty()) {
                    }
                    socket.getOutputStream().write("HTTP/1.1 200 OK\r\nContent-Length: 3\r\nConnection: close\r\n\r\nnew".getBytes(StandardCharsets.US_ASCII));
                    socket.getOutputStream().flush();
                } catch (Exception e) {
                    throw new AssertionError(e);
                }
            });
            responder.setDaemon(true);
            responder.start();
            var url = URI.create("http://localhost:" + server.getLocalPort() + "/file").toURL();
            HttpUtil.downloadTo(file.toFile(), url, Map.of(), 1024, null, Proxy.NO_PROXY).get(10, TimeUnit.SECONDS);
            assertEquals("new", Files.readString(file));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
