package jfx2web.ensemble.build;

import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** One of Ensemble's samples, with what the javadoc of its source says: name, description, related samples, API classes. */
final class Example {
    private static final Pattern TYPE = Pattern.compile("^javafx(?:\\.[a-z0-9]+)+\\.[A-Z]\\w*");
    private static final Map<String, String> NAMES = Map.of("graphics2d", "Graphics 2D", "graphics3d", "Graphics 3D", "scenegraph", "Scene Graph", "listview", "List View");
    private static final String[][] MODULES = { { "javafx.scene.control.", "controls" }, { "javafx.scene.chart.", "controls" }, { "javafx.scene.media.", "media" }, { "javafx.scene.web.", "web" },
        { "javafx.fxml.", "fxml" }, { "javafx.embed.swing.", "swing" }, { "javafx.beans.", "base" }, { "javafx.collections.", "base" }, { "javafx.event.", "base" }, { "javafx.util.", "base" } };

    final String path, name, about, type, text;
    final List<String> related = new ArrayList<>(), api = new ArrayList<>();
    private final String[] folders;
    /** Why there is no script for it; null when it runs. */
    String refused;
    long size;

    Example(Path base, Path file) throws Exception {
        path = Disk.slashes(base.relativize(file.getParent()));
        folders = path.split("/");
        text = Disk.read(file);
        var className = file.getFileName().toString().replace(".java", "");
        type = "ensemble.samples." + path.replace('/', '.') + "." + className;
        var start = text.indexOf("/**");
        var words = new StringBuilder();
        var title = className;
        for (var raw : text.substring(start + 3, text.indexOf("*/", start)).split("\n")) {
            var line = raw.strip();
            if (line.startsWith("*")) line = line.substring(1).strip();
            var tag = line.startsWith("@") ? line.split("\\s+", 2) : null;
            if (tag == null) words.append(line).append(' ');
            else if (tag.length == 2) switch (tag[0]) {
                case "@sampleName" -> title = tag[1];
                case "@related" -> related.add(tag[1]);
                case "@see" -> api(tag[1]);
                default -> { }
            }
        }
        name = title;
        about = words.toString().replaceAll("\\{@(?:code|link)\\s+([^}]*)\\}", "$1").replaceAll("<[^>]+>", " ").replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&")
            .replaceAll("\\s+", " ").replaceAll("\\.(?=[A-Z][a-z]+ )", ". ").strip();
    }

    private void api(String see) {
        var found = TYPE.matcher(see);
        if (!found.find()) return;
        var module = "graphics";
        for (var one : MODULES) if (found.group().startsWith(one[0])) module = one[1];
        api.add(found.group().substring(found.group().lastIndexOf('.') + 1) + " https://openjfx.io/javadoc/25/javafx." + module + "/" + found.group().replace('.', '/') + ".html");
    }

    static String title(String folder) { return NAMES.getOrDefault(folder, Character.toUpperCase(folder.charAt(0)) + folder.substring(1)); }

    String category() { return title(folders[0]); }

    String group() {
        var all = new ArrayList<String>();
        for (var i = 1; i < folders.length - 1; i++) all.add(title(folders[i]));
        return String.join(" ", all);
    }

    /** How other samples name this one: "/Graphics 2d/Shapes/Circle". */
    String key() { return key(String.join("", Arrays.copyOf(folders, folders.length - 1)) + name); }
    static String key(String text) { return text.toLowerCase().replaceAll("[^a-z0-9]", ""); }

    String main() { return "jfx2web.ensemble.run.S" + path.replace('/', '_'); }
    boolean has(String method) { return Pattern.compile("public\\s+void\\s+" + method + "\\s*\\(\\s*\\)").matcher(text).find(); }
    boolean runs() { return refused == null; }

    /** All samples below the folder, by category, group and name. */
    static List<Example> all(Path base, Set<String> without) throws Exception {
        var all = new ArrayList<Example>();
        for (var file : Disk.below(base, "App.java")) all.add(new Example(base, file));
        all.removeIf(e -> without.contains(e.path));
        var byKey = new HashMap<String, String>();
        for (var one : all) byKey.put(one.key(), one.path);
        for (var one : all) {
            var known = one.related.stream().map(r -> byKey.get(key(r))).filter(p -> p != null && !p.equals(one.path)).distinct().toList();
            one.related.clear();
            one.related.addAll(known);
        }
        all.sort(Comparator.comparing(Example::category).thenComparing(Example::group).thenComparing(e -> e.name));
        return all;
    }
}
