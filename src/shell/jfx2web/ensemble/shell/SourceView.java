package jfx2web.ensemble.shell;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import static jfx2web.ensemble.shell.Look.*;
import static luvml.A.*;
import static luvml.E.*;

import java.util.*;
import jfx2web.*;
import luvml.Frags;

/** The sample's Java files, coloured, with the lines that were changed for the web beside what they were. */
final class SourceView {
    private static final String ORIGINAL = "https://github.com/openjdk/jfx/tree/master/apps/samples/Ensemble8/src/samples/java/ensemble/samples/";
    private final Entry entry;
    private final Part files = Part.box(files_), summary = Part.box(null), code = Part.box(code_);
    private final List<Button> buttons = new ArrayList<>();
    private Button copy;
    private String shown;

    SourceView(Entry entry) { this.entry = entry; }

    Node view() {
        Page.read(entry.source(), this::read);
        return Part.box(source_, Part.of(h2(id("source"), tabindex("-1"), "Source")), summary, files, code);
    }

    /** First line: the script's compressed size. Then per file "@name" and its lines, each after a blank, + or -. */
    private void read(String text) {
        if (text == null) {
            summary.show(Part.of(p("The source could not be loaded.")));
            return;
        }
        var parts = new LinkedHashMap<String, List<String>>();
        List<String> lines = null;
        var all = text.split("\n");
        int changed = 0, count = 0;
        for (var i = 1; i < all.length; i++) {
            var line = all[i];
            if (line.startsWith("@")) parts.put(line.substring(1), lines = new ArrayList<>());
            else if (lines != null) {
                lines.add(line);
                if (line.startsWith("+")) changed++;
                if (!line.startsWith("-")) count++;
            }
        }
        var size = Integer.parseInt(all[0]);
        summary.show(Part.of(p((entry.runs() ? changed + " of " + count + " lines changed for the web" : count + " lines")
            + (size > 0 ? ". The whole sample, with the parts of JavaFX it uses, is " + (size + 512) / 1024 + " KB compressed. " : ". "),
            a(href(ORIGINAL + entry.path()), target("_blank"), "The original in OpenJFX"))));
        parts.forEach((name, own) -> {
            var button = new Button(name);
            button.setOnAction(e -> show(button, own));
            buttons.add(button);
            if (buttons.size() == 1) show(button, own);
        });
        var copy = Shell.button("Copy this file", "Copy", () -> { });
        copy.setOnAction(e -> {
            var content = new ClipboardContent();
            content.putString(shown);
            Clipboard.getSystemClipboard().setContent(content);
            copy.setText("Copied");
        });
        this.copy = copy;
        var row = new ArrayList<Node>(buttons);
        row.add(copy);
        files.show(row);
    }

    private void show(Button chosen, List<String> lines) {
        var on = chosen_.getClassName();
        for (var button : buttons) button.getStyleClass().remove(on);
        chosen.getStyleClass().add(on);
        shown = String.join("\n", lines.stream().filter(l -> !l.startsWith("-")).map(l -> l.isEmpty() ? l : l.substring(1)).toList()) + "\n";
        if (copy != null) copy.setText("Copy");
        var java = new JavaColours();
        var from = java.licence(lines);
        var licence = Frags.frags();
        for (var line : lines.subList(0, from)) licence.____(java.line(line));
        var rest = Frags.frags();
        for (var line : lines.subList(from, lines.size())) rest.____(java.line(line));
        code.show(Part.of(div(tabindex("0"), role("region"), ariaLabel(chosen.getText()), Frags.if_(from > 0, () -> details(summary("Licence of this file"), licence)), rest)));
    }
}
