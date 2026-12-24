package jfx2web.router;

import java.util.function.Consumer;
import org.teavm.jso.browser.*;
import org.teavm.jso.dom.events.*;
import org.teavm.jso.dom.html.*;

/** The browser's address, history and links. */
final class Browser {
    private Browser() {}

    static String query() { return Location.current().getSearch(); }

    static String encode(String text) { return Window.encodeURIComponent(text).replace("%2F", "/"); }

    static String parameter(String query, String name) {
        for (var pair : (query.startsWith("?") ? query.substring(1) : query).split("&")) {
            if (pair.startsWith(name + "=")) return decode(pair.substring(name.length() + 1).replace('+', ' '));
        }
        return null;
    }

    private static String decode(String text) {
        try {
            return Window.decodeURIComponent(text);
        } catch (RuntimeException broken) {
            return text;
        }
    }

    static void push(String href) { History.current().pushState(null, "", href); }
    static void replace(String href) { History.current().replaceState(null, "", href); }
    static void step(int steps) { History.current().go(steps); }
    static void toTop() { Window.current().scrollTo(0, 0); }

    static void onAddress(Runnable told) { Window.current().addEventListener("popstate", e -> told.run()); }

    /** A plain click on a link to this page is taken over; a click with a key held stays the browser's: a new tab, a download. */
    static void onLink(Consumer<String> clicked, Consumer<String> near) {
        var page = HTMLDocument.current();
        page.addEventListener("click", (MouseEvent e) -> {
            if (e.getButton() != MouseEvent.LEFT_BUTTON || e.getCtrlKey() || e.getMetaKey() || e.getShiftKey() || e.getAltKey()) return;
            var query = here(e.getTarget());
            if (query == null) return;
            e.preventDefault();
            clicked.accept(query);
        });
        for (var kind : new String[] { "pointerover", "focusin", "touchstart" }) page.addEventListener(kind, e -> {
            var query = here(e.getTarget());
            if (query != null) near.accept(query);
        });
    }

    /** The query of the link around the target, if it leads to this page. */
    private static String here(EventTarget target) {
        for (var at = (HTMLElement) target; at != null && at != HTMLDocument.current().getDocumentElement(); at = (HTMLElement) at.getParentNode()) {
            if (!"a".equalsIgnoreCase(at.getTagName())) continue;
            var href = at.getAttribute("href");
            if (href == null || at.hasAttribute("target")) return null;
            return href.startsWith("?") ? href : href.equals("./") ? "" : null;
        }
        return null;
    }
}
