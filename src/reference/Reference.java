import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import javax.imageio.ImageIO;

/**
 * Reference list.txt outFolder: real JavaFX draws each listed sample's createContent() to outFolder/a_b_c.png at 800x600,
 * two seconds after play(). No window is opened.
 */
public class Reference extends Application {
    public static void main(String[] args) { launch(args); }

    private List<String> paths;
    private Path out;

    @Override
    public void start(Stage stage) throws Exception {
        paths = new ArrayList<>(Files.readAllLines(Path.of(getParameters().getRaw().get(0))));
        paths.removeIf(String::isBlank);
        out = Path.of(getParameters().getRaw().get(1));
        Platform.setImplicitExit(false);
        batch(0);
    }

    private void batch(int from) {
        if (from >= paths.size()) {
            Platform.exit();
            System.exit(0);
        }
        var shots = new ArrayList<Runnable>();
        for (var path : paths.subList(from, Math.min(from + 8, paths.size()))) {
            try {
                var folder = "ensemble.samples." + path.replace('/', '.') + ".";
                var file = new File("fx/src/ensemble/samples/" + path).list((d, n) -> n.endsWith("App.java"))[0];
                var type = Class.forName(folder + file.substring(0, file.length() - 5));
                var sample = type.getDeclaredConstructor().newInstance();
                var content = (Parent) type.getMethod("createContent").invoke(sample);
                var scene = new Scene(new StackPane(content), 800, 600);
                call(sample, "play");
                shots.add(() -> {
                    try {
                        var image = scene.snapshot(null);
                        ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", out.resolve(path.replace('/', '_') + ".png").toFile());
                        call(sample, "stop");
                    } catch (Throwable failure) {
                        System.out.println(path + "\t" + failure);
                    }
                });
            } catch (Throwable failure) {
                System.out.println(path + "\t" + (failure.getCause() == null ? failure : failure.getCause()));
            }
        }
        var wait = new PauseTransition(Duration.seconds(2));
        wait.setOnFinished(e -> {
            shots.forEach(Runnable::run);
            Platform.runLater(() -> batch(from + 8));
        });
        wait.play();
    }

    private static void call(Object sample, String method) throws Exception {
        for (var m : sample.getClass().getDeclaredMethods())
            if (m.getName().equals(method) && m.getParameterCount() == 0) m.invoke(sample);
    }
}
