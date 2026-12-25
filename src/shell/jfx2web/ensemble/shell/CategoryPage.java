package jfx2web.ensemble.shell;

import javafx.scene.Node;

import static luvml.E.*;

import java.util.*;
import javafx.scene.Node;

/** A category: its samples, under their groups where it has any. */
final class CategoryPage {
    private CategoryPage() {}

    static Node[] build(String category) {
        var groups = new LinkedHashMap<String, List<Entry>>();
        for (var entry : Entry.in(category)) groups.computeIfAbsent(entry.group(), g -> new ArrayList<>()).add(entry);
        var all = new ArrayList<Node>();
        all.add(Part.of(h1(category)));
        groups.forEach((name, entries) -> {
            if (!name.isEmpty()) all.add(Tiles.heading(name));
            all.add(Tiles.of(entries));
        });
        all.add(HomePage.foot());
        return all.toArray(Node[]::new);
    }
}
