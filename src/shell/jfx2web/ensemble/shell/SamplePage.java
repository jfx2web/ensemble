package jfx2web.ensemble.shell;

import javafx.scene.Node;
import javafx.scene.control.CheckBox;

import static jfx2web.ensemble.shell.Look.*;
import static luvml.A.*;
import static luvml.E.*;

import java.util.ArrayList;
import jfx2web.*;
import jfx2web.router.Route;
import luvml.Frags;

/** A sample: what it shows, the sample running in a frame of its own, its source, and where to go from there. */
final class SamplePage {
    private final Entry entry;

    SamplePage(Entry entry) { this.entry = entry; }

    Node[] build() {
        var all = new ArrayList<Node>();
        all.add(Part.of(p(class_(crumbs_.getClassName()), a(href(Route.of("category", entry.category()).href()), entry.category()), Frags.if_(!entry.group().isEmpty(), () -> span(" / " + entry.group())))));
        all.add(Part.of(h1(entry.name())));
        all.add(Part.of(p(class_(about_.getClassName()), entry.about())));
        if (!entry.note().isEmpty()) all.add(Part.of(p(class_(note_.getClassName()), entry.note())));
        if (!entry.hint().isEmpty()) all.add(Part.of(p(class_(hint_.getClassName()), entry.hint())));
        if (entry.runs()) {
            var frame = new Frame(entry);
            var real = new CheckBox("Real size");
            real.visibleProperty().bind(frame.tooWide());
            real.managedProperty().bind(frame.tooWide());
            real.selectedProperty().addListener((o, was, now) -> frame.real(now));
            all.add(frame.node());
            all.add(Part.box(tools_, Shell.button("Restart", "Restart", frame::start), Part.of(a(href(entry.page()), target("_blank"), "Open alone")), real, around()));
        } else all.add(around());
        all.add(Part.box(columns_, new SourceView(entry).view(), aside()));
        all.add(HomePage.foot());
        return all.toArray(Node[]::new);
    }

    private Node around() {
        Entry before = entry.next(-1), after = entry.next(1);
        return Part.of(span(class_(around_.getClassName()), a(href(before.route().href()), "\u2190 " + before.name()), a(href(after.route().href()), after.name() + " \u2192")));
    }

    private Node aside() {
        var api = Frags.frags();
        for (var line : entry.api().split("\n")) if (!line.isEmpty()) {
            var space = line.indexOf(' ');
            api.____(li(a(href(line.substring(space + 1)), target("_blank"), line.substring(0, space))));
        }
        var related = Frags.frags();
        for (var other : entry.relatedEntries()) related.____(li(a(href(other.route().href()), other.name())));
        return Part.of(luvml.E.aside(
            Frags.if_(!entry.related().isEmpty(), () -> div(h2("Related samples"), ul(related))),
            Frags.if_(!entry.api().isEmpty(), () -> div(h2("JavaFX classes"), ul(api)))));
    }
}
