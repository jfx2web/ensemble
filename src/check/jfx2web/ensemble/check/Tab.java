package jfx2web.ensemble.check;

import com.fasterxml.jackson.databind.JsonNode;
import java.net.URI;
import java.net.http.WebSocket;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** One page: commands to it, its errors, and the user's mouse and keys. */
final class Tab implements WebSocket.Listener, AutoCloseable {
    private final WebSocket socket;
    private final StringBuilder part = new StringBuilder();
    private final AtomicInteger last = new AtomicInteger();
    private final Map<Integer, CompletableFuture<JsonNode>> waiting = new ConcurrentHashMap<>();
    final List<String> errors = new CopyOnWriteArrayList<>();
    final AtomicInteger requests = new AtomicInteger(), bytes = new AtomicInteger();

    Tab(String address) { socket = Chrome.HTTP.newWebSocketBuilder().buildAsync(URI.create(address), this).join(); }

    Tab ready() {
        send("Runtime.enable");
        send("Page.enable");
        send("Network.enable");
        return this;
    }

    @Override
    public CompletionStage<?> onText(WebSocket socket, CharSequence text, boolean end) {
        part.append(text);
        if (end) {
            try { heard(Chrome.JSON.readTree(part.toString())); } catch (Exception e) { errors.add("checks: " + e); }
            part.setLength(0);
        }
        socket.request(1);
        return null;
    }

    private void heard(JsonNode message) {
        if (message.has("id")) {
            var asked = waiting.remove(message.get("id").asInt());
            if (asked != null) asked.complete(message.path("result"));
            return;
        }
        var said = message.path("params");
        switch (message.path("method").asText()) {
            case "Runtime.exceptionThrown" -> errors.add(said.at("/exceptionDetails/exception/description").asText(said.at("/exceptionDetails/text").asText()));
            case "Runtime.consoleAPICalled" -> { if (said.path("type").asText().equals("error")) errors.add(said.at("/args/0/value").asText(said.at("/args/0/description").asText())); }
            case "Network.requestWillBeSent" -> requests.incrementAndGet();
            case "Network.loadingFinished" -> bytes.addAndGet(said.path("encodedDataLength").asInt());
            default -> { }
        }
    }

    /** Names and values in turn. */
    JsonNode send(String method, Object... params) {
        var all = new LinkedHashMap<String, Object>();
        for (var i = 0; i < params.length; i += 2) all.put((String) params[i], params[i + 1]);
        var id = last.incrementAndGet();
        var answer = new CompletableFuture<JsonNode>();
        waiting.put(id, answer);
        try {
            var text = Chrome.JSON.writeValueAsString(Map.of("id", id, "method", method, "params", all));
            synchronized (this) { socket.sendText(text, true).join(); }
            return answer.get(20, TimeUnit.SECONDS);
        } catch (TimeoutException late) {
            return Chrome.JSON.createObjectNode();
        } catch (Exception e) { throw new IllegalStateException(method, e); }
    }

    JsonNode ask(String expression) { return send("Runtime.evaluate", "expression", expression, "returnByValue", true, "awaitPromise", true).at("/result/value"); }
    boolean is(String expression) { return ask(expression).asBoolean(); }

    boolean until(String expression, int milliseconds) {
        for (var end = System.currentTimeMillis() + milliseconds; System.currentTimeMillis() < end; sleep(30)) if (is(expression)) return true;
        return false;
    }

    void size(int width, int height, boolean phone) { send("Emulation.setDeviceMetricsOverride", "width", width, "height", height, "deviceScaleFactor", 1, "mobile", phone); }
    void open(String address) { send("Page.navigate", "url", address); }
    String picture() { return send("Page.captureScreenshot").path("data").asText(); }
    void picture(Path file) throws Exception {
        Files.createDirectories(file.getParent());
        Files.write(file, Base64.getDecoder().decode(picture()));
    }

    void mouse(String type, double x, double y, int buttons) {
        send("Input.dispatchMouseEvent", "type", type, "x", x, "y", y, "button", type.equals("mouseMoved") && buttons == 0 ? "none" : "left", "buttons", buttons, "clickCount", type.equals("mouseMoved") ? 0 : 1);
    }

    void press(double x, double y) {
        mouse("mouseMoved", x, y, 0);
        mouse("mousePressed", x, y, 1);
        sleep(40);
        mouse("mouseReleased", x, y, 0);
    }

    void drag(double x, double y, double a, double b) {
        mouse("mouseMoved", x, y, 0);
        mouse("mousePressed", x, y, 1);
        for (var i = 1; i <= 5; i++) {
            mouse("mouseMoved", x + (a - x) * i / 5, y + (b - y) * i / 5, 1);
            sleep(30);
        }
        mouse("mouseReleased", a, b, 0);
    }

    private static final Map<String, Integer> CODES = Map.of("ArrowDown", 40, "ArrowUp", 38, "ArrowLeft", 37, "ArrowRight", 39, "Enter", 13, "Escape", 27, "Tab", 9, " ", 32, "PageDown", 34);

    /** A key by its name, or the letters of a text. */
    void key(String name) {
        var code = CODES.get(name);
        if (code == null) {
            for (var c : name.toCharArray()) letter(String.valueOf(c), Character.toUpperCase(c), Character.isLetter(c) ? "Key" + Character.toUpperCase(c) : Character.isDigit(c) ? "Digit" + c : "");
            return;
        }
        if (name.equals("Enter")) send("Input.dispatchKeyEvent", "type", "keyDown", "key", name, "code", name, "text", "\r", "windowsVirtualKeyCode", code);
        else send("Input.dispatchKeyEvent", "type", "rawKeyDown", "key", name, "code", name, "windowsVirtualKeyCode", code);
        send("Input.dispatchKeyEvent", "type", "keyUp", "key", name, "code", name, "windowsVirtualKeyCode", code);
    }

    private void letter(String text, int code, String name) {
        send("Input.dispatchKeyEvent", "type", "keyDown", "text", text, "key", text, "code", name, "windowsVirtualKeyCode", code);
        send("Input.dispatchKeyEvent", "type", "keyUp", "key", text, "code", name, "windowsVirtualKeyCode", code);
    }

    static void sleep(int milliseconds) {
        try { Thread.sleep(milliseconds); } catch (InterruptedException e) { throw new IllegalStateException(e); }
    }

    @Override public void close() {
        if (!errorsOnly()) send("Page.close");
        socket.abort();
    }

    /** The browser's own connection has no page to close. */
    private boolean errorsOnly() { return last.get() <= 1; }
}
