package jfx2web.ensemble.build;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.GZIPOutputStream;

/** Files, as the build uses them. */
final class Disk {
    private Disk() {}

    static List<Path> below(Path folder, String ending) throws IOException {
        if (!Files.isDirectory(folder)) return List.of();
        try (var all = Files.walk(folder)) {
            return all.filter(f -> f.toString().endsWith(ending) && Files.isRegularFile(f)).sorted().toList();
        }
    }

    static String read(Path file) throws IOException { return Files.readString(file).replace("\r", ""); }

    static String readOr(Path file, String other) throws IOException { return Files.exists(file) ? read(file) : other; }

    /** Leaves a file alone that has this text already. */
    static void write(Path file, String text) throws IOException {
        if (text.equals(readOr(file, null))) return;
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    static void delete(Path folder) throws IOException {
        if (!Files.exists(folder)) return;
        try (var all = Files.walk(folder)) {
            for (var file : all.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
        }
    }

    static void copy(Path from, Path to) throws IOException {
        try (var all = Files.walk(from)) {
            for (var file : all.toList()) {
                var target = to.resolve(from.relativize(file).toString());
                if (Files.isDirectory(file)) Files.createDirectories(target);
                else Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    static String hash(List<Path> files, String... more) throws Exception {
        var digest = MessageDigest.getInstance("SHA-256");
        for (var file : files) digest.update(Files.readAllBytes(file));
        for (var text : more) digest.update(text.getBytes());
        return HexFormat.of().formatHex(digest.digest(), 0, 12);
    }

    static byte[] packed(byte[] bytes) throws IOException {
        var out = new ByteArrayOutputStream();
        try (var gzip = new GZIPOutputStream(out)) { gzip.write(bytes); }
        return out.toByteArray();
    }

    static String slashes(Path path) { return path.toString().replace('\\', '/'); }
}
