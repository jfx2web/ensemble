package jfx2web.ensemble.check;

import java.nio.file.*;
import java.util.*;

/** Where a page spends its start: {@code Profile <folder> <page>}. Readable with a script built with -Dplain=true. */
final class Profile {
    public static void main(String[] args) throws Exception {
        var site = new Server(Path.of(args[0]), 0).address;
        try (var chrome = new Chrome(); var tab = chrome.tab()) {
            tab.size(1280, 800, false);
            tab.send("Profiler.enable");
            tab.send("Profiler.setSamplingInterval", "interval", 500);
            tab.send("Profiler.start");
            var start = System.currentTimeMillis();
            tab.open(site + args[1]);
            tab.until("!!document.body && !!(document.body.dataset.playing || document.body.dataset.ready)", 30000);
            System.out.println(args[1] + " ready after " + (System.currentTimeMillis() - start) + " ms, " + tab.requests + " requests");
            var profile = tab.send("Profiler.stop").path("profile");
            var names = new HashMap<Integer, String>();
            var parents = new HashMap<Integer, Integer>();
            for (var node : profile.path("nodes")) {
                names.put(node.path("id").asInt(), node.at("/callFrame/functionName").asText() + ":" + node.at("/callFrame/lineNumber").asInt());
                for (var child : node.path("children")) parents.put(child.asInt(), node.path("id").asInt());
            }
            var own = new HashMap<String, Integer>();
            var whole = new HashMap<String, Integer>();
            var times = profile.path("timeDeltas");
            for (var i = 0; i < times.size(); i++) {
                var id = profile.path("samples").get(i).asInt();
                own.merge(names.get(id), times.get(i).asInt(), Integer::sum);
                var seen = new HashSet<String>();
                for (Integer at = id; at != null; at = parents.get(at)) if (seen.add(names.get(at))) whole.merge(names.get(at), times.get(i).asInt(), Integer::sum);
            }
            print("own time", own, 22);
            print("with what it calls", whole, 45);
        }
        System.exit(0);
    }

    private static void print(String title, Map<String, Integer> times, int count) {
        System.out.println("--- " + title);
        times.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(count).forEach(e -> System.out.println(e.getValue() / 1000 + " ms  " + e.getKey()));
    }
}
