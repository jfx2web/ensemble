package jfx2web.ensemble.build;

import java.nio.file.*;
import java.util.ArrayList;
import javax.imageio.ImageIO;

/** The sizes of the pictures a sample uses, told to it, so that it need not stop and read the files for them. */
final class Pictures {
    private Pictures() {}

    static String of(Path resources, Example sample, String sources) throws Exception {
        var files = new ArrayList<>(Disk.below(resources.resolve("ensemble/samples/" + sample.path), ""));
        for (var shared : Disk.below(resources.resolve("ensemble/samples/shared-resources"), "")) if (sources.contains(shared.getFileName().toString())) files.add(shared);
        var lines = new StringBuilder();
        for (var file : files) {
            var name = file.getFileName().toString();
            if (name.startsWith("preview") || !name.matches(".*\\.(png|jpg|jpeg|gif)")) continue;
            var picture = ImageIO.read(file.toFile());
            if (picture != null) lines.append("        jfx2web.start.Files.picture(\"").append(Disk.slashes(resources.relativize(file))).append("\", ").append(picture.getWidth()).append(", ").append(picture.getHeight()).append(");\n");
        }
        return lines.toString();
    }
}
