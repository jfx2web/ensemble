package jfx2web.ensemble.build;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Turns a JavaFX source into a jfx2web source by changing only the package of what it imports. javafx.base (javafx.beans,
 * collections, event, util) stays: jfx2web uses JavaFX's own. One thing besides: a file beside a class. A browser
 * has no Class.getResource, so it becomes a call of {@code jfx2web.Resources}; so does Locale.forLanguageTag.
 */
final class Rewrite {
    private static final String OWNER = "((?:[\\w.]+\\.class|(?:this\\.)?getClass\\(\\)))";
    private static final Pattern
        IMPORT = Pattern.compile("\\bjavafx\\.(?:scene|stage|application|animation|geometry|concurrent|fxml|css|print|embed)(?:\\.[a-z][a-z0-9]*)*\\.(?=[A-Z*])"),
        PICTURE = Pattern.compile("new Image\\(\\s*" + OWNER + "\\s*\\.getResourceAsStream\\("),
        STREAM = Pattern.compile(OWNER + "\\s*\\.getResourceAsStream\\("),
        FILE = Pattern.compile(OWNER + "\\s*\\.getResource\\("),
        LOCALE = Pattern.compile("\\bLocale\\.forLanguageTag\\(");

    private Rewrite() {}

    static String java(String text) {
        text = IMPORT.matcher(text).replaceAll("jfx2web.");
        text = PICTURE.matcher(text).replaceAll("new Image(jfx2web.Resources.address($1, ");
        text = STREAM.matcher(text).replaceAll("jfx2web.Resources.stream($1, ");
        text = FILE.matcher(text).replaceAll("jfx2web.Resources.url($1, ");
        return LOCALE.matcher(text).replaceAll("jfx2web.Resources.locale(");
    }

    /** The lines of a rewritten file: " same", "+new", "-as it was". Rewriting changes lines, it does not move them. */
    static List<String> changes(String was, String now) {
        String[] a = was.stripTrailing().split("\n", -1), b = now.stripTrailing().split("\n", -1);
        var out = new ArrayList<String>();
        int i = 0, j = 0;
        while (i < a.length || j < b.length) {
            if (i < a.length && j < b.length && a[i].equals(b[j])) {
                out.add(" " + b[j++]);
                i++;
                continue;
            }
            var meet = meet(a, b, i, j);
            while (i < meet[0]) out.add("-" + a[i++]);
            while (j < meet[1]) out.add("+" + b[j++]);
        }
        return out;
    }

    /** The nearest place further down where both have the same line again. */
    private static int[] meet(String[] a, String[] b, int i, int j) {
        for (var far = 1; far <= a.length + b.length; far++) for (var x = Math.min(far, a.length - i); x >= Math.max(0, far - (b.length - j)); x--) {
            int p = i + x, q = j + far - x;
            if (p == a.length && q == b.length || p < a.length && q < b.length && a[p].equals(b[q]) && !a[p].isBlank()) return new int[] { p, q };
        }
        return new int[] { a.length, b.length };
    }
}
