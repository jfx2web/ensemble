package jfx2web.ensemble.shell;

import java.util.*;
import jfx2web.router.Route;

/** A sample as its javadoc describes it. {@code related}: paths; {@code api}: a line "Name address" per class. */
record Entry(String path, String name, String category, String group, String about, boolean runs, String note, String hint, String related, String api) {
    private static final Map<String, Entry> BY_PATH = new HashMap<>();

    static { for (var entry : Catalogue.ALL) BY_PATH.put(entry.path, entry); }

    static Entry at(String path) { return BY_PATH.get(path); }

    static List<Entry> at(String[] paths) { return Arrays.stream(paths).map(BY_PATH::get).filter(Objects::nonNull).toList(); }

    static List<String> categories() { return Catalogue.ALL.stream().map(Entry::category).distinct().toList(); }

    static List<Entry> in(String category) { return Catalogue.ALL.stream().filter(e -> e.category.equals(category)).toList(); }

    Route route() { return Route.of("sample", path); }
    String picture() { return "ensemble/samples/" + path + "/preview.png"; }
    String page() { return "sample/" + path + ".html"; }
    String script() { return "run/" + path + ".js"; }
    String source() { return "source/" + path + ".txt"; }
    List<Entry> relatedEntries() { return at(related.split(" ")); }

    /** The sample so many places further in its category, around the end. */
    Entry next(int steps) {
        var all = Catalogue.ALL;
        return all.get(Math.floorMod(all.indexOf(this) + steps, all.size()));
    }

    /** How well the words fit: 0 for not at all. */
    int fits(String[] words) {
        var total = 0;
        for (var word : words) {
            var one = fits(word);
            if (one == 0) return 0;
            total += one;
        }
        return total;
    }

    private int fits(String word) {
        var low = name.toLowerCase();
        if (low.startsWith(word)) return 100;
        if (low.contains(word)) return 60;
        if (path.contains(word)) return 40;
        if (api.toLowerCase().contains("/" + word)) return 20;
        return about.toLowerCase().contains(word) ? 5 : 0;
    }
}
