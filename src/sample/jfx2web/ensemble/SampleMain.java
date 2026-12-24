package jfx2web.ensemble;

import java.util.function.Supplier;
import jfx2web.*;
import org.teavm.jso.browser.*;
import org.teavm.jso.core.JSString;
import org.teavm.jso.dom.html.HTMLDocument;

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
            holder.setStyle("width: 100vw; height: 100vh; overflow: auto; grid-template-columns: minmax(min-content, 1fr); grid-template-rows: minmax(min-content, 1fr)");
            stage.setScene(new Scene(holder));
            stage.show();
            Platform.runLater(this::play);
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

    /** On the body for the checks, and to the page around this one: "state|address|width|height|text". */
    private static void tell(String state, String text) {
        var page = HTMLDocument.current();
        page.getBody().setAttribute("data-" + state, text);
        var around = Window.current().getParent();
        if (around == Window.current()) return;
        var all = page.getElementById("sample");
        // 0: it has the room it needs
        int width = all == null || all.getScrollWidth() <= all.getClientWidth() ? 0 : all.getScrollWidth(), height = all == null || all.getScrollHeight() <= all.getClientHeight() ? 0 : all.getScrollHeight();
        var here = Location.current();
        around.postMessage(JSString.valueOf(state + "|" + here.getPathName() + "|" + width + "|" + height + "|" + text), here.getProtocol() + "//" + here.getHost());
    }
}
