package jfx2web.ensemble.build;

import java.nio.file.*;
import java.util.*;

/** samples.txt: what we know about single samples. Lines "without|not|featured|note|hint path text". */
final class Settings {
    final Map<String, String> without = new HashMap<>(), not = new HashMap<>(), notes = new HashMap<>(), hints = new HashMap<>();
    final List<String> featured = new ArrayList<>();

    Settings(Path file) throws Exception {
        for (var line : Disk.read(file).split("\n")) {
            if (line.isBlank() || line.startsWith("#")) continue;
            var part = line.split(" ", 3);
            switch (part[0]) {
                case "without" -> without.put(part[1], part[2]);
                case "not" -> { not.put(part[1], part[2]); notes.put(part[1], part[2]); }
                case "note" -> notes.put(part[1], part[2]);
                case "hint" -> hints.put(part[1], part[2]);
                case "featured" -> featured.add(part[1]);
                default -> throw new IllegalArgumentException("samples.txt: " + line);
            }
        }
    }
}
