package jfx2web.ensemble.shell;

import java.util.*;
import java.util.function.Consumer;
import org.teavm.jso.ajax.XMLHttpRequest;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.*;

/** What the shell asks of the browser, through TeaVM's own classes for it. */
final class Page {
    private static final Set<String> ASKED = new HashSet<>();

    private Page() {}

    private static HTMLDocument page() { return HTMLDocument.current(); }

    /** The text of a file; null when it could not be loaded. */
    static void read(String url, Consumer<String> text) {
        var asked = new XMLHttpRequest();
        asked.open("GET", url);
        asked.onComplete(() -> text.accept(asked.getStatus() == 200 ? asked.getResponseText() : null));
        asked.send();
    }

    /** Into the browser's cache, once: the sample that is likely to be opened next. */
    static void fetchSoon(String script) {
        if (!ASKED.add(script)) return;
        page().getHead().withChild("link", link -> {
            link.setAttribute("rel", "prefetch");
            link.setAttribute("as", "script");
            link.setAttribute("href", script);
        });
    }

    /** What the page showed before this program ran. */
    static void clearFirst() { if (page().getElementById("first") instanceof HTMLElement first) first.delete(); }

    static void ready() { page().getBody().setAttribute("data-ready", "true"); }

    static void focus(String id) { if (page().getElementById(id) instanceof HTMLElement found) found.focus(); }

    static void reveal(String id) {
        if (!(page().getElementById(id) instanceof HTMLElement found)) return;
        found.scrollIntoView();
        found.focus();
    }

    static boolean typing() {
        var now = page().getActiveElement();
        return now != null && ("input".equalsIgnoreCase(now.getTagName()) || "textarea".equalsIgnoreCase(now.getTagName()));
    }

    /** Scrolls only the box, never the page. */
    static void intoView(String box, String inside) {
        var around = page().querySelector(box);
        var found = around == null ? null : around.querySelector(inside);
        if (found == null) return;
        var outer = around.getBoundingClientRect();
        var inner = found.getBoundingClientRect();
        if (inner.getTop() < outer.getTop() || inner.getBottom() > outer.getBottom()) around.setScrollTop(around.getScrollTop() + inner.getTop() - outer.getTop() - outer.getHeight() / 2);
    }

    static double number(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException none) {
            return 0;
        }
    }

    static Window window() { return Window.current(); }
}
