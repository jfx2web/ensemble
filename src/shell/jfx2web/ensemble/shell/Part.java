package jfx2web.ensemble.shell;

import javafx.scene.Node;
import javafx.scene.layout.Region;

import static luvml.E.*;

import java.util.function.Function;
import jfx2web.*;
import luvx.Frag_I;
import luvx.mutable.MutableElement_I;

/** An HTML element as a node of the scene. What it holds is laid out by the page's style sheet ({@link Look}). */
final class Part extends Region {
    private final Function<Frag_I<?>, MutableElement_I<?>> make;

    Part(Look look, Function<Frag_I<?>, MutableElement_I<?>> make, Node... children) {
        this.make = make;
        if (look != null) getStyleClass().add(look.getClassName());
        getChildren().addAll(children);
    }

    static Part box(Look look, Node... children) { return new Part(look, all -> div(all), children); }
    static Part text(Look look, String text) { return new Part(look, all -> div(text)); }
    /** Plain markup without nodes in it. In a box of its own, because a node's classes are those of its style class list. */
    static Part of(MutableElement_I<?> markup) { return new Part(null, all -> div(markup)); }

    void show(Node... now) { getChildren().setAll(now); }
    void show(java.util.List<? extends Node> now) { getChildren().setAll(now); }

    void mark(Look look, boolean on) {
        var name = look.getClassName();
        if (!on) getStyleClass().remove(name);
        else if (!getStyleClass().contains(name)) getStyleClass().add(name);
    }

    @Override
    public javafx.collections.ObservableList<Node> getChildren() { return super.getChildren(); }

    @Override
    protected MutableElement_I<?> web_render() { return make.apply(web_childrenFragment()); }
}
