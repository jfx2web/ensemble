import java.util.*;
import javafx.application.*;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;

/** What JavaFX makes of a sample: its nodes with their place in the scene, their size and their preferred size. {@code Bounds <class> ...} */
public class Bounds extends Application {
    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) throws Exception {
        for (var name : getParameters().getRaw()) {
            var type = Class.forName("ensemble.samples." + name);
            var root = (Parent) type.getMethod("createContent").invoke(type.getConstructor().newInstance());
            var scene = new Scene(new StackPane(root), 800, 600);
            scene.getRoot().applyCss();
            scene.getRoot().layout();
            System.out.println("== " + name);
            print(root, 1);
        }
        Platform.exit();
        System.exit(0);
    }

    static void print(Node node, int depth) {
        if (depth > 6) return;
        var b = node.localToScene(node.getLayoutBounds());
        System.out.printf(Locale.ROOT, "%s%s %s at %.1f %.1f, %.1f x %.1f, pref %.1f x %.1f%s%n", "  ".repeat(depth), node.getClass().getSimpleName(), node.getStyleClass(), b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight(),
            node.prefWidth(-1), node.prefHeight(-1), node.getEffect() == null ? "" : " " + node.getEffect().getClass().getSimpleName() + " " + node.getBoundsInLocal());
        if (node instanceof Parent p && !(node instanceof Shape)) for (var child : p.getChildrenUnmodifiable().subList(0, Math.min(8, p.getChildrenUnmodifiable().size()))) print(child, depth + 1);
    }
}
