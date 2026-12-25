package jfx2web.ensemble.build;

import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Builds the whole site into target/site: the shell, and every sample as a page of its own with its script and sources.
 * With a text only the samples whose path matches it are compiled; what did not change is never compiled again.
 * Oracle's samples and pictures come from a clone of openjdk/jfx and are never part of this repository.
 */
public final class Build {
    static final Path SITE = Path.of("target/site"), WORK = Path.of("target/work"), GEN = WORK.resolve("gen"), CLASSES = WORK.resolve("classes");
    static final Path
        ENSEMBLE = from("ENSEMBLE_SRC", "../jfx/apps/samples/Ensemble8/src/samples");
    private final Path originals = ENSEMBLE.resolve("java/ensemble/samples");
    private final Compiler compiler = new Compiler(CLASSES);
    private Settings settings;
    private List<Example> samples;
    private String common;

    private static Path from(String variable, String other) { return Path.of(System.getenv().getOrDefault(variable, other)); }

    public static void main(String[] args) throws Exception {
        var started = System.currentTimeMillis();
        var build = new Build();
        build.settings = new Settings(Path.of("samples.txt"));
        build.samples = Example.all(build.originals, build.settings.without.keySet());
        build.library();
        build.compile();
        var made = build.scripts(Pattern.compile(args.length == 0 ? "" : args[0]));
        build.files();
        new ShellBuild(build.compiler, build.samples, build.settings, build.common).run();
        Disk.write(Path.of("target/built.txt"), String.join("\n", build.samples.stream().filter(Example::runs).map(s -> s.path).toList()) + "\n");
        Disk.write(Path.of("target/left-out.txt"), String.join("\n", build.samples.stream().filter(s -> !s.runs()).map(s -> s.path + "\t" + s.refused).toList()) + "\n");
        System.out.println(build.samples.stream().filter(Example::runs).count() + " of " + build.samples.size() + " samples run, " + made + " compiled now; shell " + Disk.packed(Files.readAllBytes(SITE.resolve("shell.js"))).length / 1024
            + " KB compressed; " + (System.currentTimeMillis() - started) / 1000 + " s");
        System.exit(0);
    }

    static void stop(List<String[]> errors) {
        for (var error : errors.subList(0, Math.min(20, errors.size()))) System.err.println(error[0] + ":" + error[1]);
        System.exit(1);
    }

    /** The router and the page around a sample. The library is a jar, as for any app: see pom.xml. */
    private void library() throws Exception {
        var files = new ArrayList<Path>();
        for (var folder : List.of("src/router", "src/sample")) files.addAll(Disk.below(Path.of(folder), ".java"));
        var hashed = new ArrayList<>(files);
        for (var jar : System.getProperty("java.class.path").split(java.io.File.pathSeparator)) if (jar.contains("jfx2web")) hashed.add(Path.of(jar));
        common = Disk.hash(hashed);
        if (common.equals(Disk.readOr(WORK.resolve("common.txt"), ""))) return;
        Disk.delete(CLASSES);
        Files.createDirectories(CLASSES);
        var errors = compiler.java(files);
        if (!errors.isEmpty()) stop(errors);
        Files.deleteIfExists(WORK.resolve("samples.txt"));
        Disk.delete(SITE.resolve("ensemble"));
        Disk.write(WORK.resolve("common.txt"), common);
    }

    /** The samples as they are, and a main class for each. One that cannot run has a page that says so. */
    private void compile() throws Exception {
        Disk.delete(GEN);
        var files = new ArrayList<Path>();
        for (var sample : samples) {
            sample.refused = settings.not.get(sample.path);
            if (!sample.runs()) continue;
            Disk.write(main(sample), mainClass(sample));
            files.addAll(Disk.below(originals.resolve(sample.path), ".java"));
            files.add(main(sample));
        }
        var stamp = Disk.hash(files, common);
        var known = WORK.resolve("samples.txt");
        var before = Disk.readOr(known, "").split("\n");
        if (before[0].equals(stamp)) {
            for (var i = 1; i < before.length; i++) for (var sample : samples) if (before[i].startsWith(sample.path + "\t")) sample.refused = before[i].substring(sample.path.length() + 1);
            return;
        }
        for (var errors = compiler.java(files); !errors.isEmpty(); errors = compiler.java(files)) {
            var some = false;
            for (var error : errors) for (var sample : samples) {
                if (!sample.runs() || !error[0].contains("/ensemble/samples/" + sample.path + "/") && !error[0].endsWith("/" + main(sample).getFileName())) continue;
                sample.refused = "javac: " + error[1];
                files.removeAll(Disk.below(originals.resolve(sample.path), ".java"));
                files.remove(main(sample));
                some = true;
            }
            if (!some) stop(errors);
        }
        Disk.write(known, stamp + "\n" + String.join("\n", samples.stream().filter(s -> !s.runs()).map(s -> s.path + "\t" + s.refused).toList()));
    }

    private Path main(Example sample) { return GEN.resolve(sample.main().replace('.', '/') + ".java"); }

    private String mainClass(Example sample) throws Exception {
        var sources = new StringBuilder();
        for (var file : Disk.below(originals.resolve(sample.path), ".java")) sources.append(Disk.read(file));
        var waits = sources.indexOf("showAndWait") >= 0;
        return "package jfx2web.ensemble.run;\n\nimport jfx2web.ensemble.*;\n\n/** Written by the build. */\npublic final class " + sample.main().substring(sample.main().lastIndexOf('.') + 1)
            + " {\n    public static void main(String[] args) {\n" + (waits ? "        jfx2web.Waiting.allow();\n" : "") + Pictures.of(ENSEMBLE.resolve("resources"), sample, sources.toString()) + "        SampleMain.run(() -> {\n            var a = new " + sample.type
            + "();\n            return new Sample(a::createContent, " + action(sample, "play") + ", " + action(sample, "stop") + ");\n        }, args);\n    }\n}\n";
    }

    private static String action(Example sample, String method) { return sample.has(method) ? "a::" + method : "() -> { }"; }

    /** One script per sample. */
    private int scripts(Pattern only) throws Exception {
        var wanted = new LinkedHashMap<String, Path>();
        var stamps = new HashMap<String, String>();
        for (var sample : samples) {
            if (!sample.runs()) continue;
            var own = new ArrayList<>(Disk.below(originals.resolve(sample.path), ".java"));
            own.add(main(sample));
            var stamp = Disk.hash(own, common);
            var script = SITE.resolve("run/" + sample.path + ".js");
            if (stamp.equals(Disk.readOr(stampFile(sample), "")) && Files.exists(script) || !only.matcher(sample.path).find()) continue;
            wanted.put(sample.main(), script);
            stamps.put(sample.main(), stamp);
        }
        if (!wanted.isEmpty()) System.out.println("compiling " + wanted.size() + " samples");
        compiler.scripts(wanted, Integer.parseInt(System.getenv().getOrDefault("JOBS", "2")), (main, why) -> {
            for (var sample : samples) if (sample.main().equals(main)) try {
                if (why == null) Disk.write(stampFile(sample), stamps.get(main));
                else {
                    sample.refused = "TeaVM: " + why;
                    System.out.println("refused by TeaVM: " + sample.path + ": " + why);
                }
            } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
        });
        for (var sample : samples) if (sample.runs() && !Files.exists(SITE.resolve("run/" + sample.path + ".js"))) sample.refused = "not built";
        return wanted.size();
    }

    private static Path stampFile(Example sample) { return WORK.resolve("stamps/" + sample.path + ".txt"); }

    /** Pictures and sounds, the samples' own stylesheets as web CSS, their pages and sources. */
    private void files() throws Exception {
        var pictures = SITE.resolve("ensemble");
        if (!Files.exists(pictures)) {
            Disk.copy(ENSEMBLE.resolve("resources/ensemble"), pictures);
            for (var path : settings.without.keySet()) Disk.delete(pictures.resolve("samples/" + path));
            for (var file : Disk.below(pictures, "")) if (file.getFileName().toString().startsWith("oracle.")) Files.delete(file);
            var css = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin/java").toString(), "-Xmx256m", "-cp", CLASSES + java.io.File.pathSeparator + System.getProperty("java.class.path"),
                "jfx2web.css.FxCssFiles", ENSEMBLE.resolve("resources/ensemble").toString(), pictures.toString()).redirectErrorStream(true).redirectOutput(WORK.resolve("css.log").toFile()).start().waitFor();
            if (css != 0) System.out.println("stylesheets not converted, see target/work/css.log");
        }
        for (var sample : samples) {
            var script = SITE.resolve("run/" + sample.path + ".js");
            sample.size = sample.runs() ? Disk.packed(Files.readAllBytes(script)).length : 0;
            if (sample.runs()) Disk.write(SITE.resolve("sample/" + sample.path + ".html"), "<!DOCTYPE html>\n" + ShellBuild.text(Pages.sample(sample)) + "\n");
            Disk.write(SITE.resolve("source/" + sample.path + ".txt"), sources(sample));
        }
    }

    /** The size of the script, then "@name" and the lines of each file, the main one first. */
    private String sources(Example sample) throws Exception {
        var out = new StringBuilder().append(sample.size).append('\n');
        var files = new ArrayList<>(Disk.below(originals.resolve(sample.path), ".java"));
        files.sort(Comparator.comparing((Path f) -> !f.toString().endsWith("App.java")).thenComparing(Path::toString));
        for (var file : files) {
            out.append('@').append(Disk.slashes(originals.resolve(sample.path).relativize(file))).append('\n');
            for (var line : Disk.read(file).stripTrailing().split("\n", -1)) out.append(' ').append(line).append('\n');
        }
        return out.toString();
    }
}
