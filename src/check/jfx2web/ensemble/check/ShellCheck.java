package jfx2web.ensemble.check;

import java.nio.file.*;

/** The page around the samples, used as a visitor does: links, back and forward, search, the keyboard alone, a phone. */
final class ShellCheck {
    private static int good, bad;
    private static final String TITLE = "document.querySelector('h1')?.textContent";

    public static void main(String[] args) throws Exception {
        var site = new Server(Path.of("target/site"), 0).address;
        try (var chrome = new Chrome()) {
            try (var tab = chrome.tab()) { links(tab, site); }
            try (var tab = chrome.tab()) { keys(tab, site); }
            try (var tab = chrome.tab()) { phone(tab, site); }
        }
        System.out.println(good + " good, " + bad + " bad");
        System.exit(bad == 0 ? 0 : 1);
    }

    private static void check(String what, boolean fine) {
        if (fine) good++;
        else {
            bad++;
            System.out.println("BAD: " + what);
        }
    }

    private static void check(Tab tab, String what, String expression) {
        var fine = tab.until(expression, 6000);
        check(fine ? what : what + "   (title: " + tab.ask(TITLE).asText() + ", address: " + tab.ask("location.search").asText() + ", focus: " + tab.ask("document.activeElement.outerHTML.slice(0, 120)").asText() + ")", fine);
    }

    private static void press(Tab tab, String selector) {
        var at = tab.ask("(() => { const e = document.querySelector(" + Hand.quote(selector) + "); if (!e) return null; e.scrollIntoView({ block: 'center' }); const r = e.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; })()");
        check("there is " + selector, at.isArray());
        if (at.isArray()) tab.press(at.get(0).asDouble(), at.get(1).asDouble());
    }

    private static String title(String text) { return TITLE + " === " + Hand.quote(text); }

    private static void links(Tab tab, String site) {
        tab.size(1280, 900, false);
        tab.open(site + "?sample=graphics2d/stopwatch");
        check(tab, "an address leads straight to a sample", title("Stopwatch"));
        check(tab, "and it runs", Measure.runs("graphics2d/stopwatch"));
        check(tab, "the tab says its name", "document.title.startsWith('Stopwatch')");
        check(tab, "its place at the side is marked", "document.querySelector('.side a.here')?.textContent === 'Stopwatch'");
        check(tab, "its source is shown", "document.querySelectorAll('.code .line').length > 50");
        check(tab, "the source as it is in OpenJFX", "document.querySelector('.code').textContent.includes('import javafx.') && document.querySelector('.source').textContent.includes('not one changed')");
        press(tab, ".files button:nth-child(2)");
        check(tab, "another file of it", "document.querySelector('.files .chosen')?.textContent === 'Dial.java' && document.querySelector('.code').textContent.includes('class Dial')");
        press(tab, "aside a[href^='?sample']");
        check(tab, "a related sample", "location.search !== '?sample=graphics2d/stopwatch' && !document.title.startsWith('Stopwatch')");
        check(tab, "starts at the top", "scrollY === 0");
        check(tab, "with one frame only", "document.querySelectorAll('iframe').length === 1");
        tab.ask("history.back()");
        check(tab, "the browser's back", title("Stopwatch"));
        press(tab, "#do-forward");
        check(tab, "forward by the button", "!document.title.startsWith('Stopwatch')");
        press(tab, "#do-back");
        check(tab, "back by the button", title("Stopwatch"));
        press(tab, ".brand");
        check(tab, "home", title("JavaFX samples, running in your browser") + " && location.search === ''");
        press(tab, ".side a.category:nth-of-type(1)");
        check(tab, "a category", title("Animation") + " && document.querySelectorAll('.tile').length === 13");
        press(tab, ".tile");
        check(tab, "a sample by its picture", "document.querySelectorAll('.stage iframe').length === 1");
        press(tab, "#do-restart");
        check(tab, "runs again after Restart", "!!document.querySelector('.stage iframe')?.contentDocument?.body?.dataset.playing");
        tab.open(site + "?sample=no/such");
        check(tab, "an unknown address says so", TITLE + "?.startsWith('There is no sample')");
        tab.open(site + "?sample=graphics3d/cube");
        check(tab, "a sample that does not run says so", "document.querySelector('.note')?.textContent.includes('no 3D') && !document.querySelector('iframe') && document.querySelectorAll('.code .line').length > 20");
        check("no script errors: " + tab.errors, tab.errors.isEmpty());
    }

    private static void keys(Tab tab, String site) {
        tab.size(1280, 900, false);
        tab.open(site);
        tab.until("!!document.body?.dataset.ready", 9000);
        tab.key("/");
        check(tab, "/ goes to the search", "document.activeElement.id === 'search' && document.activeElement.value === ''");
        tab.key("pie");
        check(tab, "typing searches", TITLE + "?.includes('samples for') && document.querySelectorAll('.tile').length > 1 && location.search === '?search=pie'");
        tab.key("ArrowDown");
        check(tab, "down goes to the first result", "document.activeElement.classList.contains('tile')");
        tab.key("ArrowRight");
        check(tab, "right to the second", "document.activeElement === document.querySelectorAll('.tile')[1]");
        tab.key("Enter");
        check(tab, "Enter opens it", "!!document.querySelector('.stage iframe')");
        tab.ask("history.back()");
        check(tab, "back to the results", "document.querySelectorAll('.tile').length > 1 && document.getElementById('search').value === 'pie'");
        tab.key("/");
        check(tab, "/ goes back to the search", "document.activeElement.id === 'search'");
        tab.key("Enter");
        check(tab, "Enter in the search opens the best", "!!document.querySelector('.stage iframe') && " + TITLE + "?.includes('Pie')");
        var before = tab.ask(TITLE).asText();
        tab.key("Escape");
        tab.key("n");
        check(tab, "n: the next sample", TITLE + " !== " + Hand.quote(before));
        tab.key("p");
        check(tab, "p: the one before", title(before));
        tab.key("s");
        check(tab, "s: the source", "document.activeElement.id === 'source' && scrollY > 0");
        tab.key("r");
        check(tab, "r: into the running sample", "document.activeElement.id === 'running'");
        tab.until("!!document.querySelector('.stage iframe')?.contentDocument?.body?.dataset.playing", 15000); // before that it hears no key
        tab.key("Escape");
        check(tab, "Escape: out of it", "document.activeElement.id !== 'running'");
        tab.key("h");
        check(tab, "h: home", "location.search === ''");
        for (var i = 0; i < 4; i++) tab.key("Tab");
        check(tab, "Tab goes through the page and shows where it is", "document.activeElement !== document.body && getComputedStyle(document.activeElement).outlineStyle !== 'none'");
        check("no script errors: " + tab.errors, tab.errors.isEmpty());
    }

    private static void phone(Tab tab, String site) throws Exception {
        tab.size(390, 800, true);
        tab.open(site + "?sample=graphics2d/brickbreaker");
        check(tab, "a sample on a phone", Measure.runs("graphics2d/brickbreaker"));
        check(tab, "a wide one is drawn smaller", "(() => { const f = document.querySelector('.stage iframe'), s = document.querySelector('.stage').getBoundingClientRect(), r = f.getBoundingClientRect(); return f.offsetWidth === 960 && Math.abs(r.width - s.width) < 4 && Math.abs(r.height - s.height) < 4; })()");
        check(tab, "nothing sticks out of the page", "document.documentElement.scrollWidth <= innerWidth");
        press(tab, ".tools .check-box");
        check(tab, "in its real size it scrolls", "document.querySelector('.stage').scrollWidth >= 955 && getComputedStyle(document.querySelector('.stage')).overflowX === 'auto'");
        tab.ask("scrollTo(0, 0)");
        check(tab, "the side is away", "getComputedStyle(document.querySelector('.side')).display === 'none'");
        press(tab, "#do-categories");
        check(tab, "and opens", "getComputedStyle(document.querySelector('.side')).display === 'block'");
        tab.picture(Path.of("target/look/phone-side.png"));
        press(tab, ".side a.category:nth-of-type(1)");
        check(tab, "a category closes it", title("Animation") + " && getComputedStyle(document.querySelector('.side')).display === 'none'");
        check(tab, "fingers have room", "[...document.querySelectorAll('.bar button, .tile')].every(e => !e.offsetHeight || e.offsetHeight >= 38)");
        check("no script errors: " + tab.errors, tab.errors.isEmpty());
    }
}
