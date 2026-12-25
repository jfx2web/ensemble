package jfx2web.ensemble.shell;

import javafx.scene.Node;

import static jfx2web.ensemble.shell.Look.*;
import static luvml.A.*;
import static luvml.E.*;

import jfx2web.*;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.*;

/**
 * The area where a sample runs, in a page of its own: it starts fast, and nothing of it is left when it goes. It gets
 * the height it needs, and is drawn smaller when it is wider than the area; {@link #real} shows it in its size, to scroll.
 */
final class Frame {
    private static Frame shown;
    private final Entry entry;
    private final Part area = Part.box(stage_);
    private final javafx.beans.property.BooleanProperty tooWide = new javafx.beans.property.SimpleBooleanProperty();
    private int width, height;
    private boolean real;

    static {
        Window.current().onMessage(e -> { if (shown != null) shown.told(e.getDataAsString()); });
        Window.current().addEventListener("resize", e -> { if (shown != null) shown.fit(); });
    }

    Frame(Entry entry) {
        this.entry = entry;
        shown = this;
        start();
    }

    Node node() { return area; }
    javafx.beans.value.ObservableBooleanValue tooWide() { return tooWide; }

    /** Until the sample answers, its picture is shown. */
    void start() {
        width = height = 0;
        area.show(Part.of(img(class_(waiting_.getClassName()), src(entry.picture()), alt(""))),
            Part.of(iframe(id("running"), src(entry.page()), titleAttr(entry.name() + ", running"), allow("autoplay; fullscreen"))));
    }

    /** "state|address|width|height|text", see SampleMain. */
    private void told(String message) {
        var said = message.split("\\|", 5);
        if (said.length < 5 || !said[1].endsWith("/" + entry.page())) return;
        if (said[0].equals("left")) {
            Window.current().focus();
            Page.focus("page");
            return;
        }
        if (said[0].equals("error")) {
            area.show(Part.of(p(class_(note_.getClassName()), "This sample stopped with an error: " + said[4])));
            return;
        }
        if (area.getChildren().size() > 1) area.getChildren().remove(0);
        width = Math.max(width, (int) Page.number(said[2]));
        height = Math.max(height, (int) Page.number(said[3]));
        fit();
    }

    void real(boolean on) {
        real = on;
        fit();
    }

    private void fit() {
        var box = HTMLDocument.current().querySelector("." + stage_.getClassName());
        var frame = box == null ? null : box.querySelector("iframe");
        if (frame == null) return;
        var room = box.getClientWidth();
        var share = width > room ? (double) room / width : 1;
        var small = share < 1 && !real;
        var high = share < 1 && height > 0 ? height : Math.max(height, LEAST);
        style(frame, "width", share < 1 ? width + "px" : null);
        style(frame, "height", high + "px");
        style(frame, "transform", small ? "scale(" + share + ")" : null);
        style(box, "height", (small ? Math.ceil(high * share) : high) + "px");
        style(box, "overflow-x", share < 1 && real ? "auto" : null);
        tooWide.set(share < 1);
    }

    private static final int LEAST = 400;

    private static void style(HTMLElement element, String property, String value) {
        if (value == null) element.getStyle().removeProperty(property);
        else element.getStyle().setProperty(property, value);
    }
}
