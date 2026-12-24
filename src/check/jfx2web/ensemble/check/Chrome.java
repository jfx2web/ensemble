package jfx2web.ensemble.check;

import com.fasterxml.jackson.databind.*;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.util.concurrent.ThreadLocalRandom;

/** Headless Chrome, driven over its debugging port. */
final class Chrome implements AutoCloseable {
    static final ObjectMapper JSON = new ObjectMapper();
    static final HttpClient HTTP = HttpClient.newHttpClient();
    private final Process process;
    private final int port = ThreadLocalRandom.current().nextInt(9400, 9900);

    Chrome() throws Exception {
        var profile = Files.createTempDirectory("ensemble-chrome");
        process = new ProcessBuilder(System.getenv().getOrDefault("CHROME", "C:/Program Files/Google/Chrome/Application/chrome.exe"), "--headless=new", "--user-data-dir=" + profile, "--remote-debugging-port=" + port,
            "--no-first-run", "--disable-gpu", "--autoplay-policy=no-user-gesture-required", "about:blank").redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        Runtime.getRuntime().addShutdownHook(new Thread(this::close));
        for (var i = 0; i < 100; i++) try { get("version"); return; } catch (java.io.IOException notYet) { Thread.sleep(200); }
        throw new IllegalStateException("Chrome does not answer");
    }

    private JsonNode get(String what) throws Exception {
        return JSON.readTree(HTTP.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/json/" + what)).build(), HttpResponse.BodyHandlers.ofString()).body());
    }

    /** A window of its own: a tab behind another one draws no frames. */
    Tab tab() throws Exception {
        try (var browser = new Tab(get("version").get("webSocketDebuggerUrl").asText())) {
            var id = browser.send("Target.createTarget", "url", "about:blank", "newWindow", true).get("targetId").asText();
            for (var target : get("list")) if (target.get("id").asText().equals(id)) return new Tab(target.get("webSocketDebuggerUrl").asText()).ready();
        }
        throw new IllegalStateException("no tab");
    }

    @Override public void close() {
        process.descendants().forEach(ProcessHandle::destroyForcibly);
        process.destroyForcibly();
    }
}
