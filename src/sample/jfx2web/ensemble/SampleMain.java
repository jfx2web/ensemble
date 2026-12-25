package jfx2web.ensemble;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import jfx2web.Theme;

import java.util.function.Supplier;
import jfx2web.*;
import org.teavm.jso.browser.*;
import org.teavm.jso.core.JSString;
import org.teavm.jso.dom.events.KeyboardEvent;
import org.teavm.jso.dom.html.*;

/** One sample as a page of its own: centred, a resizable one as large as the window, a larger one scrolls. */
public final class SampleMain extends Application {
    private final Supplier<Sample> maker;
    private Sample sample;

    private SampleMain(Supplier<Sample> maker) { this.maker = maker; }

    public static void run(Supplier<Sample> maker, String[] args) { launch(() -> new SampleMain(maker), args); }

    @Override
    public void start(Stage stage) {
        try {
            Theme.modena();
            sample = maker.get();
            var holder = new StackPane(sample.content().make());
            holder.setId("sample");
            holder.setStyle("width: 100vw; height: 100vh; overflow: hidden; grid-template-columns: minmax(min-content, 1fr); grid-template-rows: minmax(min-content, 1fr)");
            stage.setScene(new Scene(holder));
            stage.show();
            Platform.runLater(this::play);
            Window.current().addEventListener("resize", e -> room());
            // out of the frame by the keyboard, unless the sample uses the key itself
            Window.current().addEventListener("keydown", (KeyboardEvent e) -> { if ("Escape".equals(e.getKey())) tell("left", ""); });
        } catch (Throwable failure) {
            failed(failure);
        }
    }

    private void play() {
        try {
            sample.play().run();
            tell("playing", "true");
            // pictures and fonts that arrive later can make it larger
            for (var later : new int[] { 400, 2000 }) Window.setTimeout(() -> tell("playing", "true"), later);
        } catch (Throwable failure) {
            failed(failure);
        }
    }

    @Override
    public void stop() throws Exception { if (sample != null) sample.stop().run(); }

    private static void failed(Throwable failure) {
        tell("error", failure.getClass().getName() + ": " + failure.getMessage());
        failure.printStackTrace();
    }

    /** The room the sample needs and does not have, 0 where it has it; only then it scrolls. What only looks larger, by an effect or a movement, does not count. */
    private static int[] room() {
        var all = HTMLDocument.current().getElementById("sample");
        if (all == null || !(all.getFirstChild() instanceof HTMLElement content)) return new int[2];
        int width = content.getOffsetWidth() > all.getClientWidth() ? content.getOffsetWidth() : 0, height = content.getOffsetHeight() > all.getClientHeight() ? content.getOffsetHeight() : 0;
        all.getStyle().setProperty("overflow", width + height > 0 ? "auto" : "hidden");
        return new int[] { width, height };
    }

    /** On the body for the checks, and to the page around this one: "state|address|width|height|text". */
    private static void tell(String state, String text) {
        HTMLDocument.current().getBody().setAttribute("data-" + state, text);
        var room = room();
        var around = Window.current().getParent();
        if (around == Window.current()) return;
        var here = Location.current();
        around.postMessage(JSString.valueOf(state + "|" + here.getPathName() + "|" + room[0] + "|" + room[1] + "|" + text), here.getProtocol() + "//" + here.getHost());
    }
}
