package jfx2web.ensemble.shell;

import javafx.scene.Node;

import static luvml.E.*;

import java.util.*;
import javafx.scene.Node;

/** The samples that fit what is typed in the search field, the best first. */
final class Results {
    private Results() {}

    static List<Entry> find(String text) {
        var words = text.trim().toLowerCase().split(" ");
        return Catalogue.ALL.stream().filter(e -> e.fits(words) > 0).sorted(Comparator.comparingInt((Entry e) -> -e.fits(words))).toList();
    }

    static Entry best(String text) {
        var all = text.isBlank() ? List.<Entry>of() : find(text);
        return all.isEmpty() ? null : all.get(0);
    }

    static Node[] build(String text) {
        var found = find(text);
        var count = found.isEmpty() ? "No sample fits \u201c" + text + "\u201d" : found.size() + (found.size() == 1 ? " sample for \u201c" : " samples for \u201c") + text + "\u201d";
        return new Node[] { Part.of(h1(count)), Part.of(p(found.isEmpty() ? "Search looks at names, descriptions and the JavaFX classes a sample shows." : "Enter opens the first one.")), Tiles.of(found) };
    }

    static Node[] unknown(String path) {
        return new Node[] { Part.of(h1("There is no sample \u201c" + path + "\u201d")), Part.of(p("Look for it in the categories, or search.")) };
    }
}
