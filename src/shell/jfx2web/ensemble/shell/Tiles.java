package jfx2web.ensemble.shell;

import javafx.scene.Node;

import static jfx2web.ensemble.shell.Look.*;
import static luvml.A.*;
import static luvml.E.*;

import java.util.List;
import javafx.scene.Node;
import luvml.Frags;

/** Samples as links with their pictures. */
final class Tiles {
    private Tiles() {}

    static Node of(List<Entry> entries) {
        var all = Frags.frags();
        for (var entry : entries) all.____(a(class_(tile_.getClassName(), entry.runs() ? "" : silent_.getClassName()), href(entry.route().href()),
            img(src(entry.picture()), alt(""), width("206"), height("152"), loading("lazy")),
            span(class_(name_.getClassName()), entry.name()),
            Frags.if_(!entry.runs(), () -> span(class_(badge_.getClassName()), "not on the web"))));
        return Part.of(div(class_(tiles_.getClassName()), all));
    }

    static Node heading(String text) { return Part.of(h2(text)); }
}
