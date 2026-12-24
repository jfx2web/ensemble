package jfx2web.router;

import java.util.function.Consumer;
import javafx.beans.property.*;

/**
 * Switches the content of one page by its address, without loading the page again. The app follows
 * {@link #routeProperty()}; the browser's back and forward buttons change it, and so does every ordinary link to an
 * address of this page ({@code <a href="?sample=...">}), which keeps "open in a new tab" and "copy link" working.
 */
public final class Router {
    private final ReadOnlyObjectWrapper<Route> route = new ReadOnlyObjectWrapper<>(this, "route", new Route(Browser.query()));
    private Consumer<Route> soon = to -> { };

    public Router() {
        Browser.onAddress(() -> route.set(new Route(Browser.query())));
        Browser.onLink(query -> go(new Route(query)), query -> soon.accept(new Route(query)));
    }

    public ReadOnlyObjectProperty<Route> routeProperty() { return route.getReadOnlyProperty(); }
    public Route getRoute() { return route.get(); }

    /** A new entry in the browser's history. */
    public void go(Route to) {
        if (to.equals(getRoute())) return;
        Browser.push(to.href());
        route.set(to);
        Browser.toTop();
    }

    /** The same entry with another address: for a search that follows the typing. */
    public void replace(Route to) {
        if (to.equals(getRoute())) return;
        Browser.replace(to.href());
        route.set(to);
    }

    /** Told when the user points at a link, touches it or reaches it by keyboard: time to fetch what it will need. */
    public void onSoon(Consumer<Route> action) { soon = action; }

    public void back() { Browser.step(-1); }
    public void forward() { Browser.step(1); }
}
