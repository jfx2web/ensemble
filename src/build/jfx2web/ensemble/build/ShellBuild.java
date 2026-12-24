package jfx2web.ensemble.build;

import java.io.File;
import java.nio.file.*;
import java.util.*;

/** The page around the samples. It knows their names and descriptions; the rest it loads when it is asked for. */
final class ShellBuild {
    private final Compiler compiler;
    private final List<Example> samples;
    private final Settings settings;
    private final String common;

    ShellBuild(Compiler compiler, List<Example> samples, Settings settings, String common) {
        this.compiler = compiler;
        this.samples = samples;
        this.settings = settings;
        this.common = common;
    }

    void run() throws Exception {
        var catalogue = Build.WORK.resolve("shell/jfx2web/ensemble/shell/Catalogue.java");
        Disk.write(catalogue, catalogue());
        var files = new ArrayList<>(Disk.below(Path.of("src/shell"), ".java"));
        files.add(catalogue);
        var errors = compiler.java(files);
        if (!errors.isEmpty()) Build.stop(errors);
        var stamp = Disk.hash(files, common);
        var known = Build.WORK.resolve("shell.txt");
        var script = Build.SITE.resolve("shell.js");
        if (!stamp.equals(Disk.readOr(known, "")) || !Files.exists(script)) {
            compiler.scripts(Map.of("jfx2web.ensemble.shell.Shell", script), 1, (main, why) -> { if (why != null) Build.stop(List.<String[]>of(new String[] { "shell", why })); });
            Disk.write(known, stamp);
        }
        var look = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin/java").toString(), "-Xmx128m", "-cp", Build.CLASSES + File.pathSeparator + System.getProperty("java.class.path"), "jfx2web.ensemble.shell.Look")
            .redirectError(ProcessBuilder.Redirect.INHERIT).start();
        var css = new String(look.getInputStream().readAllBytes());
        if (look.waitFor() != 0) System.exit(1);
        Disk.write(Build.SITE.resolve("index.html"), "<!DOCTYPE html>\n" + text(Pages.shell(css.strip())) + "\n");
        for (var name : List.of("favicon.png", "NOTICE.txt")) Files.copy(Path.of("src/web", name), Build.SITE.resolve(name), StandardCopyOption.REPLACE_EXISTING);
    }

    static String text(luvx.Frag_I<?> html) { return luvml.o.XHtmlStringRenderer.asFormatted(html); }

    private String catalogue() {
        var known = new HashSet<String>();
        for (var sample : samples) known.add(sample.path);
        var rows = new ArrayList<String>();
        for (var s : samples) rows.add("        new Entry(" + String.join(", ", java(s.path), java(s.name), java(s.category()), java(s.group()), java(s.about), String.valueOf(s.runs()),
            java(settings.notes.getOrDefault(s.path, s.runs() ? "" : "Does not run here yet.")), java(settings.hints.getOrDefault(s.path, "")), java(String.join(" ", s.related)), java(String.join("\n", s.api))) + ")");
        return "package jfx2web.ensemble.shell;\n\nimport java.util.List;\n\n/** Written by the build from the samples' javadoc. */\nfinal class Catalogue {\n    private Catalogue() {}\n\n    static final List<Entry> ALL = List.of(new Entry[] {\n"
            + String.join(",\n", rows) + "\n    });\n\n    static final String FEATURED = " + java(String.join(" ", settings.featured.stream().filter(known::contains).toList())) + ";\n}\n";
    }

    private static String java(String text) { return '"' + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + '"'; }
}
