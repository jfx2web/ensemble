package jfx2web.ensemble.shell;

import javafx.scene.Node;

import static jfx2web.ensemble.shell.Look.*;
import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import javafx.scene.Node;
import jfx2web.router.Route;

final class HomePage {
    private HomePage() {}

    static Node[] build() {
        var all = new ArrayList<Node>();
        var running = Catalogue.ALL.stream().filter(Entry::runs).count();
        all.add(Part.of(section(class_(hero_.getClassName()),
            h1("JavaFX samples, running in your browser"),
            p("This is Ensemble, JavaFX's own demo app. " + running + " of its samples run here through jfx2web: the Java source is the original, with only its imports and the way it finds its files changed. Every sample shows which lines that was."),
            p(class_(keys_.getClassName()), kbd("/"), " search ", kbd("n"), " next sample ", kbd("p"), " previous ", kbd("h"), " home"))));
        all.add(Tiles.heading("A good start"));
        all.add(Tiles.of(Entry.at(Catalogue.FEATURED.split(" "))));
        for (var category : Entry.categories()) {
            all.add(Part.of(h2(a(href(Route.of("category", category).href()), category))));
            all.add(Tiles.of(Entry.in(category)));
        }
        all.add(foot());
        return all.toArray(Node[]::new);
    }

    static Node foot() {
        return Part.of(footer(p(a(href("https://github.com/jfx2web"), "jfx2web on GitHub"), " \u00b7 ", a(href("NOTICE.txt"), target("_blank"), "Licences")),
            p("The samples and their pictures are from OpenJFX, Copyright (c) 2008, 2016, Oracle and/or its affiliates, under a BSD licence. jfx2web is not affiliated with Oracle or OpenJFX.")));
    }
}
