package jfx2web.ensemble.check;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Pattern;

/**
 * Opens every sample the way a user does, by a click on its link in the shell, looks whether it runs and draws, does what
 * there is to do with it, and takes pictures: {@code Check [text]}. The result is in target/check.txt and target/shots.
 */
final class Check {
    private static final Path SHOTS = Path.of("target/shots");

    public static void main(String[] args) throws Exception {
        var wanted = Pattern.compile(args.length == 0 ? "" : args[0]);
        var paths = new ConcurrentLinkedQueue<>(Files.readAllLines(Path.of("target/built.txt")).stream().filter(p -> !p.isBlank() && wanted.matcher(p).find()).toList());
        var results = new ConcurrentSkipListMap<String, String>();
        var site = new Server(Path.of("target/site"), 0).address;
        var hands = Integer.getInteger("hands", 4);
        try (var chrome = new Chrome(); var pool = Executors.newFixedThreadPool(hands)) {
            for (var i = 0; i < hands; i++) pool.submit(() -> {
                try (var tab = chrome.tab()) {
                    tab.size(1440, 1000, false);
                    tab.open(site);
                    if (!tab.until("!!document.body?.dataset.ready", 20000)) results.put("the shell", "does not start: " + tab.errors);
                    for (String path; (path = paths.poll()) != null;) results.put(path, sample(tab, path));
                } catch (Throwable e) {
                    results.put("the checks", String.valueOf(e));
                }
            });
            pool.shutdown();
            pool.awaitTermination(20, TimeUnit.MINUTES);
        }
        var lines = new ArrayList<String>();
        results.forEach((path, result) -> lines.add(result + "\t" + path));
        Files.write(Path.of("target/check.txt"), lines);
        lines.stream().filter(l -> !l.startsWith("works") && !l.startsWith("runs")).forEach(System.out::println);
        System.out.println(results.size() + " samples: " + count(results, "works") + " did what was asked, " + count(results, "runs") + " run with nothing to do, " + (results.size() - count(results, "works") - count(results, "runs")) + " failed");
        System.exit(0);
    }

    private static long count(Map<String, String> results, String word) { return results.values().stream().filter(r -> r.equals(word)).count(); }

    private static String sample(Tab tab, String path) throws Exception {
        tab.errors.clear();
        var category = path.split("/")[0];
        tab.mouse("mouseMoved", 5, 5, 0);
        // first the category at the side, then the sample below it
        tab.ask("(document.querySelector('.side a[href=\"?sample=" + path + "\"]') || [...document.querySelectorAll('.side a.category')].find(a => a.textContent.toLowerCase().replace(/[^a-z0-9]/g, '').startsWith('" + category + "'))).scrollIntoView({ block: 'center' })");
        if (!link(tab, path)) {
            press(tab, "[...document.querySelectorAll('.side a.category')].find(a => a.textContent.toLowerCase().replace(/[^a-z0-9]/g, '').startsWith('" + category + "'))");
            tab.until("!!document.querySelector('.side a[href=\"?sample=" + path + "\"]')", 3000);
        }
        press(tab, "document.querySelector('.side a[href=\"?sample=" + path + "\"]')");
        var hand = new Hand(tab);
        var running = tab.until(Measure.runs(path), 15000);
        if (!running) return "does not start: " + (tab.errors.isEmpty() ? tab.ask("document.querySelector('.stage')?.textContent").asText("") : tab.errors.get(0).lines().findFirst().orElse(""));
        Tab.sleep(1200);
        var name = path.replace('/', '_') + ".png";
        hand.middle(0, 0);
        tab.picture(SHOTS.resolve(name));
        if (empty(hand)) return "draws nothing";
        var act = Acts.of(path);
        var wrong = act == null ? null : act.on(hand);
        if (act != null) tab.picture(SHOTS.resolve("acted/" + name));
        return !tab.errors.isEmpty() ? "exception: " + tab.errors.get(0).lines().findFirst().orElse("") : wrong != null ? wrong : act == null ? "runs" : "works";
    }

    private static boolean link(Tab tab, String path) { return tab.is("!!document.querySelector('.side a[href=\"?sample=" + path + "\"]')"); }

    private static void press(Tab tab, String element) {
        if (!tab.until("!!(" + element + ")", 8000)) throw new IllegalStateException("not on the page: " + element);
        var at = tab.ask("(() => { const e = " + element + "; e.scrollIntoView({ block: 'center' }); const r = e.getBoundingClientRect(); return [r.x + 40, r.y + r.height / 2]; })()");
        tab.press(at.get(0).asDouble(), at.get(1).asDouble());
    }

    /** The same picture with the sample hidden. */
    private static boolean empty(Hand hand) {
        var with = hand.tab.picture();
        hand.ask("page.getElementById('sample').style.visibility = 'hidden'");
        Tab.sleep(100);
        var without = hand.tab.picture();
        hand.ask("page.getElementById('sample').style.visibility = ''");
        return with.equals(without);
    }
}
