package jfx2web.ensemble.build;

import java.io.File;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import javax.tools.*;
import org.teavm.backend.javascript.JSModuleType;
import org.teavm.diagnostics.DefaultProblemTextConsumer;
import org.teavm.tooling.*;
import org.teavm.vm.TeaVMOptimizationLevel;

/** javac, and TeaVM, which makes one script of a main class and all it uses. Both inside this program: no start-up each time. */
final class Compiler {
    final Path classes;

    Compiler(Path classes) { this.classes = classes; }

    /** The errors: file and message; empty when everything compiled. */
    List<String[]> java(List<Path> files) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        var found = new DiagnosticCollector<JavaFileObject>();
        try (var manager = compiler.getStandardFileManager(found, null, null)) {
            var options = List.of("-nowarn", "--release", "21", "-proc:none", "-Xmaxerrs", "20000", "-d", classes.toString(), "-cp", classes + File.pathSeparator + System.getProperty("java.class.path"));
            if (compiler.getTask(null, manager, found, options, null, manager.getJavaFileObjectsFromPaths(files)).call()) return List.of();
        }
        var errors = new ArrayList<String[]>();
        for (var one : found.getDiagnostics()) if (one.getKind() == Diagnostic.Kind.ERROR)
            errors.add(new String[] { one.getSource() == null ? "" : one.getSource().getName().replace('\\', '/'), one.getLineNumber() + ": " + one.getMessage(null).lines().findFirst().orElse("") });
        return errors;
    }

    /** This program is to be started again: see build.sh. */
    static final int AGAIN = 3;

    /**
     * Main class to script, so many at a time; tells for each why it failed, or null. The first one is alone: TeaVM started
     * twice at the same moment has once missed its own classes, in every compilation after it. If that happens still, the
     * program ends with {@link #AGAIN}.
     */
    void scripts(Map<String, Path> wanted, int atATime, BiConsumer<String, String> told) {
        var rest = new ArrayList<>(wanted.keySet());
        if (rest.isEmpty()) return;
        one(rest.get(0), wanted, told);
        try (var pool = Executors.newFixedThreadPool(atATime)) {
            for (var main : rest.subList(1, rest.size())) pool.submit(() -> one(main, wanted, told));
        }
    }

    private void one(String main, Map<String, Path> wanted, BiConsumer<String, String> told) {
        String why;
        try {
            why = script(main, wanted.get(main));
        } catch (Throwable failure) {
            why = String.valueOf(failure);
        }
        if (why != null && why.contains("org.teavm.jso.impl.JS")) {
            System.out.println("TeaVM misses its own classes, starting again");
            Runtime.getRuntime().halt(AGAIN);
        }
        synchronized (told) { told.accept(main, why); }
    }

    private String script(String main, Path script) throws Exception {
        Files.createDirectories(script.getParent());
        var tool = new TeaVMTool();
        tool.setLog(new EmptyTeaVMToolLog());
        tool.setClassLoader(new URLClassLoader(new URL[] { classes.toUri().toURL() }, Compiler.class.getClassLoader()));
        tool.setMainClass(main);
        tool.setEntryPointName("start");
        tool.setTargetType(TeaVMTargetType.JAVASCRIPT);
        tool.setJsModuleType(JSModuleType.UMD);
        tool.setTargetDirectory(script.getParent().toFile());
        tool.setTargetFileName(script.getFileName().toString());
        tool.setObfuscated(!Boolean.getBoolean("plain"));
        tool.setStrict(false);
        tool.setAsyncEnabled(true);
        tool.setOptimizationLevel(TeaVMOptimizationLevel.ADVANCED);
        tool.generate();
        var problems = tool.getProblemProvider().getSevereProblems();
        if (problems.isEmpty()) return null;
        var text = new DefaultProblemTextConsumer();
        problems.get(0).render(text);
        Files.deleteIfExists(script);
        return text.getText() + " at " + problems.get(0).getLocation();
    }
}
