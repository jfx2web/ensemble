package jfx2web.ensemble.shell;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.layout.Region;

import static jfx2web.ensemble.shell.Look.*;
import static luvml.A.*;
import static luvml.E.*;

import java.util.*;
import jfx2web.*;
import jfx2web.router.Route;

/** The categories, and under the one that is open its samples. On a phone it opens over the page. */
final class Side extends Region {
    private final Map<Entry, Part> samples = new HashMap<>();
    private final Map<String, Part> categories = new LinkedHashMap<>();
    private final Part list = Part.box(null);
    private String open;
    private Entry current;

    Side() {
        getStyleClass().add(side_.getClassName());
        for (var name : Entry.categories()) {
            var count = String.valueOf(Entry.in(name).size());
            categories.put(name, new Part(category_, all -> a(href(Route.of("category", name).href()), span(name), span(class_(count_.getClassName()), count))));
        }
        getChildren().add(list);
        fill();
    }

    @Override
    protected luvx.mutable.MutableElement_I<?> web_render() { return nav(ariaLabel("Categories"), web_childrenFragment()); }

    void here(String category, Entry sample) {
        if (!Objects.equals(category, open)) {
            open = category;
            fill();
        }
        categories.forEach((name, link) -> link.mark(here_, name.equals(category) && sample == null));
        if (samples.get(current) instanceof Part was) was.mark(here_, false);
        current = sample;
        if (samples.get(sample) instanceof Part now) {
            now.mark(here_, true);
            Platform.runLater(() -> Page.intoView("." + side_.getClassName(), "." + here_.getClassName()));
        }
    }

    private void fill() {
        samples.clear();
        var all = new ArrayList<Node>();
        categories.forEach((name, link) -> {
            all.add(link);
            if (name.equals(open)) for (var entry : Entry.in(name)) {
                var one = new Part(sample_, inside -> a(href(entry.route().href()), entry.name()));
                one.mark(silent_, !entry.runs());
                samples.put(entry, one);
                all.add(one);
            }
        });
        list.show(all);
    }

    void toggle() {
        var name = open_.getClassName();
        if (!getStyleClass().remove(name)) getStyleClass().add(name);
    }

    void close() { getStyleClass().remove(open_.getClassName()); }
}
