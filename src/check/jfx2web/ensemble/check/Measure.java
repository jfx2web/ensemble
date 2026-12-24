package jfx2web.ensemble.check;

import java.nio.file.*;

/**
 * How long pages take on a slow line (10 Mbit/s, 60 ms there and back) and a processor four times slower than this one:
 * {@code Measure <folder> <page> ...}. Then, in the new shell, how long a switch from one sample to the next takes.
 */
final class Measure {
    private static final String READY = "!!document.body && !!(document.body.dataset.playing || document.body.dataset.ready || document.querySelector('#menu'))";

    public static void main(String[] args) throws Exception {
        var site = new Server(Path.of(args[0]), 0).address;
        try (var chrome = new Chrome()) {
            for (var i = 1; i < args.length; i++) try (var tab = slow(chrome)) {
                var start = System.currentTimeMillis();
                tab.open(site + args[i]);
                var done = tab.until(READY, 60000);
                var ready = System.currentTimeMillis() - start;
                Tab.sleep(1500);
                System.out.println((args[i].isEmpty() ? "home" : args[i]) + ": first picture " + tab.ask("Math.round(performance.getEntriesByName('first-contentful-paint')[0]?.startTime || 0)").asInt() + " ms, "
                    + (done ? "ready " + ready + " ms, " : "never ready, ") + tab.requests + " requests, " + tab.bytes.get() / 1024 + " KB");
            }
            if (Files.exists(Path.of(args[0], "shell.js"))) switches(chrome, site);
        }
        System.exit(0);
    }

    private static Tab slow(Chrome chrome) throws Exception {
        var tab = chrome.tab();
        tab.size(1280, 800, false);
        tab.send("Network.emulateNetworkConditions", "offline", false, "latency", 60, "downloadThroughput", 1.25e6, "uploadThroughput", 6e5);
        tab.send("Emulation.setCPUThrottlingRate", "rate", 4);
        return tab;
    }

    /** By links at the side, with half a second for the hand to get there. */
    private static void switches(Chrome chrome, String site) throws Exception {
        try (var tab = slow(chrome)) {
            tab.open(site + "?sample=graphics2d/stopwatch");
            tab.until(runs("graphics2d/stopwatch"), 60000);
            Tab.sleep(1500);
            for (var next : new String[] { "graphics2d/puzzle", "graphics2d/displayshelf", "graphics2d/stopwatch" }) {
                var at = tab.ask("(() => { const r = document.querySelector('.side a[href=\"?sample=" + next + "\"]').getBoundingClientRect(); return [r.x + 40, r.y + 10]; })()");
                tab.mouse("mouseMoved", at.get(0).asDouble(), at.get(1).asDouble(), 0);
                Tab.sleep(500);
                var start = System.currentTimeMillis();
                tab.press(at.get(0).asDouble(), at.get(1).asDouble());
                var page = tab.until("document.querySelector('.side a.here')?.getAttribute('href') === '?sample=" + next + "'", 20000);
                var shown = System.currentTimeMillis() - start;
                var done = tab.until(runs(next), 20000);
                System.out.println("switch to " + next + ": page " + (page ? shown + " ms" : "never") + ", sample running " + (done ? System.currentTimeMillis() - start + " ms" : "never"));
            }
        }
    }

    static String runs(String path) {
        return "(() => { const f = document.querySelector('.stage iframe'); return !!f && f.src.endsWith('/sample/" + path + ".html') && !!f.contentDocument?.body?.dataset.playing; })()";
    }
}
