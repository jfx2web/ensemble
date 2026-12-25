package jfx2web.ensemble.shell;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import static jfx2web.ensemble.shell.Look.*;
import static luvml.A.*;
import static luvml.E.*;

import jfx2web.*;
import javafx.scene.control.Button;
import jfx2web.router.*;

/** The page around the samples: categories at the side, search, back and forward above, and what the address asks for. */
public final class Shell extends Application {
    private final Router router = new Router();
    private final TextField search = new TextField();
    private final Side side = new Side();
    private final Part page = new Part(content_, all -> luvml.E.main(tabindex("-1"), all));
    private Stage stage;
    private Entry shown;

    public static void main(String[] args) { launch(Shell::new, args); }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        page.setId("page");
        var frame = Part.box(frame_, bar(), side, page);
        var scene = new Scene(frame);
        scene.setOnKeyPressed(this::key);
        router.routeProperty().addListener((o, was, now) -> show(now));
        router.onSoon(to -> { if (Entry.at(to.get("sample")) instanceof Entry e && e.runs()) Page.fetchSoon(e.script()); });
        show(router.getRoute());
        Page.clearFirst();
        stage.setScene(scene);
        stage.show();
        Page.ready();
    }

    private Node bar() {
        search.setPromptText("Search samples");
        search.getStyleClass().add(search_.getClassName());
        search.setId("search");
        search.textProperty().addListener((o, was, now) -> searched(now.trim()));
        search.setOnAction(e -> { if (Results.best(search.getText()) instanceof Entry best) router.go(best.route()); });
        var menu = button("Categories", "\u2630", () -> side.toggle());
        menu.getStyleClass().add(menu_.getClassName());
        return new Part(bar_, all -> header(all),
            menu,
            Part.of(a(class_(brand_.getClassName()), href("./"), img(src("favicon.png"), alt(""), width("32"), height("32")), span("Ensemble"))),
            button("Back", "\u2190", router::back), button("Forward", "\u2192", router::forward), search);
    }

    static Button button(String name, String sign, Runnable action) {
        var button = new Button(sign);
        button.setTooltip(new Tooltip(name));
        button.setOnAction(e -> action.run());
        button.setId("do-" + name.toLowerCase().replace(' ', '-'));
        return button;
    }

    /** The first letter makes an entry in the history, the others change it. */
    private void searched(String text) {
        var asked = router.getRoute().get("search");
        if (text.equals(asked == null ? "" : asked)) return;
        var to = text.isEmpty() ? Route.HOME : Route.of("search", text);
        if (asked == null) router.go(to);
        else router.replace(to);
    }

    private void show(Route route) {
        side.close();
        String sample = route.get("sample"), category = route.get("category"), asked = route.get("search");
        shown = sample == null ? null : Entry.at(sample);
        if (asked == null && !search.getText().isEmpty()) search.setText("");
        if (asked != null && !asked.equals(search.getText().trim())) search.setText(asked);
        side.here(shown != null ? shown.category() : category, shown);
        if (shown != null) page.show(new SamplePage(shown).build());
        else if (asked != null) page.show(Results.build(asked));
        else if (category != null && Entry.categories().contains(category)) page.show(CategoryPage.build(category));
        else if (sample != null) page.show(Results.unknown(sample));
        else page.show(HomePage.build());
        stage.setTitle(shown != null ? shown.name() + " - Ensemble in jfx2web" : category != null ? category + " - Ensemble in jfx2web" : "Ensemble, JavaFX's demo app, in jfx2web");
        if (shown != null) Platform.runLater(() -> { for (var steps = 1; steps > -2; steps -= 2) if (shown != null && shown.next(steps).runs()) Page.fetchSoon(shown.next(steps).script()); });
    }

    /** Single keys, so that nobody has to hold two; not while typing. */
    private void key(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) {
            side.close();
            Page.focus("page");
            return;
        }
        if (e.isControlDown() || e.isAltDown() || e.isMetaDown()) return;
        if (e.getCode().isArrowKey()) {
            if (Arrows.go(e.getCode())) e.consume();
            return;
        }
        if (Page.typing()) return;
        switch (e.getText()) {
            // afterwards: the key itself is not to be typed there
            case "/" -> Platform.runLater(() -> Page.focus("search"));
            case "n" -> router.go((shown == null ? Catalogue.ALL.get(0) : shown.next(1)).route());
            case "p" -> { if (shown != null) router.go(shown.next(-1).route()); }
            case "h" -> router.go(Route.HOME);
            case "s" -> Page.reveal("source");
            case "r" -> Page.reveal("running");
            default -> { }
        }
    }
}
