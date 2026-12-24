package jfx2web.ensemble.check;

import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.GZIPOutputStream;

/** A folder over http on this machine, compressed as a web server does it. As a program: {@code Server <folder> [port]}. */
final class Server {
    private static final Map<String, String> TYPES = Map.ofEntries(Map.entry("html", "text/html"), Map.entry("js", "text/javascript"), Map.entry("css", "text/css"), Map.entry("txt", "text/plain; charset=utf-8"),
        Map.entry("png", "image/png"), Map.entry("jpg", "image/jpeg"), Map.entry("gif", "image/gif"), Map.entry("svg", "image/svg+xml"), Map.entry("wav", "audio/wav"), Map.entry("mp3", "audio/mpeg"), Map.entry("mp4", "video/mp4"));
    /** Seconds; 0 while the site is being worked on: {@code -Dage=0}. */
    private static final int AGE = Integer.getInteger("age", 600);
    private final Path folder;
    private final Map<String, byte[]> packed = new ConcurrentHashMap<>();
    final String address;

    Server(Path folder, int port) throws IOException {
        this.folder = folder.toAbsolutePath().normalize();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", this::answer);
        server.setExecutor(Executors.newCachedThreadPool(work -> {
            var thread = new Thread(work);
            thread.setDaemon(true);
            return thread;
        }));
        server.start();
        address = "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }

    public static void main(String[] args) throws Exception {
        System.out.println(new Server(Path.of(args[0]), args.length > 1 ? Integer.parseInt(args[1]) : 0).address);
        Thread.currentThread().join();
    }

    private void answer(HttpExchange exchange) throws IOException {
        try (exchange) {
            var file = folder.resolve(exchange.getRequestURI().getPath().substring(1)).normalize();
            if (Files.isDirectory(file)) file = file.resolve("index.html");
            if (!file.startsWith(folder) || !Files.isRegularFile(file)) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            var name = file.getFileName().toString();
            var type = TYPES.getOrDefault(name.substring(name.lastIndexOf('.') + 1).toLowerCase(), "application/octet-stream");
            var headers = exchange.getResponseHeaders();
            headers.set("content-type", type);
            headers.set("cache-control", "max-age=" + AGE);
            byte[] body;
            if (type.startsWith("text") || type.contains("svg")) {
                headers.set("content-encoding", "gzip");
                {
                    var known = file;
                    body = packed.computeIfAbsent(file + "@" + Files.getLastModifiedTime(file), f -> pack(known));
                }
            } else body = Files.readAllBytes(file);
            exchange.sendResponseHeaders(200, body.length == 0 ? -1 : body.length);
            exchange.getResponseBody().write(body);
        } catch (IOException gone) {
            // the browser left the page
        }
    }

    private static byte[] pack(Path file) {
        var out = new ByteArrayOutputStream();
        try (var gzip = new GZIPOutputStream(out)) { Files.copy(file, gzip); } catch (IOException e) { throw new UncheckedIOException(e); }
        return out.toByteArray();
    }
}
