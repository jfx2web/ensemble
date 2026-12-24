package jfx2web.ensemble.check;

import static java.util.Map.entry;
import static jfx2web.ensemble.check.Act.*;

import java.util.Map;
import java.util.regex.Pattern;

/** The main action of every sample that has one. */
final class Acts {
    private static final Pattern RUNNING = Pattern.compile("^animation|^charts/(line/stock|scatter/animated)|^controls/progressindicator|^graphics2d/(canvas|colorfulcircles|digitalclock|gauge)");
    /** The films come from a slow server. */
    private static final Act PLAYS = soon("[...page.querySelectorAll('video')].some(v => v.currentTime > 0)", 25000, "it plays");
    private static final Map<String, Act> ALL = Map.ofEntries(
        entry("animation/timeline", all(click("Start"), moves(), click("Stop"))),
        entry("charts/pie/drilldown", changes(all(on(".chart-pie"), Act.wait(1200)))),
        entry("controls/accordion", all(click("String", 700), shows("Hello World."), click("Control", 700), shows("Press"))),
        entry("controls/button/colorbutton", changes(hover("Red"))),
        entry("controls/button/graphicbutton", changes(on("button"))),
        entry("controls/button/pillbutton", changes(click("Center"))),
        entry("controls/checkbox", changes(click("Simple checkbox"))),
        entry("controls/choicebox", all(changes(on(".choice-box")), changes(keys("ArrowDown", "Enter")))),
        entry("controls/colorpicker", changes(on(".color-picker"))),
        entry("controls/datepicker", all(on(".date-picker .arrow-button"), so("!!page.querySelector('.date-picker-popup')", "the calendar opens"), click("15"), so("[...page.querySelectorAll('.date-picker input')].some(i => i.value.includes('15'))", "the day is taken over"))),
        entry("controls/dialog", all(click("Create Alert", 600), so("!!page.querySelector('.dialog-pane')", "a dialog"))),
        entry("controls/htmleditor", changes(click("Show the HTML below", 500))),
        entry("controls/hyperlink", changes(click("Hyperlink"))),
        entry("controls/listview/horizontallistview", changes(click("Row 2"))),
        entry("controls/listview/listviewcellfactory", changes(on(".list-cell"))),
        entry("controls/listview/simplelistview", all(changes(click("Row 2")), changes(keys("ArrowDown")))),
        entry("controls/menu", changes(click("Options", 500))),
        entry("controls/pagination", all(click("3", 800), shows("PAGE 3"))),
        entry("controls/radiobutton", changes(click("Bye"))),
        entry("controls/scrollbar", changes(drag(".scroll-bar .thumb", 60, 0))),
        entry("controls/spinner", changes(on(".increment-arrow-button"))),
        entry("controls/splitpane", changes(drag(".split-pane-divider", 40, 0))),
        entry("controls/tab", all(click("Longer Tab", 400), shows("Closing policy for tabs:"), click("Tab 1", 400), changes(click("Add Tab", 400)))),
        entry("controls/tablecellfactory", changes(on(".check-box"))),
        entry("controls/tableview", all(click("First", 400), so("page.querySelector('.table-row-cell .table-cell').textContent.trim() === 'Emma'", "sorted by first name"))),
        entry("controls/text/searchbox", all(on("input"), keys("abc"), so("page.querySelector('input').value === 'abc'", "typed"), so("page.defaultView.getComputedStyle(page.querySelector('.search-box .button')).visibility === 'visible'", "the clear button shows"))),
        entry("controls/text/textfield", all(on("input"), keys("abc"), so("page.querySelector('input').value.includes('abc')", "typed"))),
        entry("controls/text/textformatter", all(on("input"), changes(keys("12")))),
        entry("controls/text/textvalidator", all(on("input"), keys("abc"), so("!!page.querySelector('.validation-error')", "marked as an error"))),
        entry("controls/togglebutton", all(click("Dog"), so("[...page.querySelectorAll('svg text, .label')].some(e => e.textContent === 'Dog')", "names the dog"))),
        entry("controls/toolbar/styledtoolbar", changes(click("Button 1"))),
        entry("controls/toolbar/toolbar", changes(click("Options"))),
        entry("controls/treetableview", changes(on(".tree-disclosure-node"))),
        entry("controls/treeview", changes(click("Child Node 1"))),
        entry("controls/webview", all(on("input"), keys("x"))),
        entry("graphics2d/bouncingballs", all(at(-140, -90), moves())),
        entry("graphics2d/brickbreaker", all(at(0, 330), Act.wait(3000), at(0, 330), Act.wait(300), at(0, 250), moves())),
        entry("graphics2d/calc", changes(at(-70, 30))),
        entry("graphics2d/displayshelf", changes(all(at(200, 0), Act.wait(700)))),
        entry("graphics2d/puzzle", all(changes(click("Shuffle", 1300)), changes(click("Solve", 1300)))),
        entry("graphics2d/stopwatch", all(at(81, -134), moves())),
        entry("language/changelistener", all(click("Add listener"), shows("listener added"))),
        entry("language/concurrency/service", soon("[...page.querySelectorAll('.table-cell')].some(e => e.textContent.trim() === '5000')", 20000, "the table is filled")),
        entry("language/concurrency/task", soon("[...page.querySelectorAll('.table-cell')].some(e => e.textContent.trim() === '5000')", 20000, "the table is filled")),
        entry("language/observablelist", changes(all(click("Add list listener"), click("Replace random integer")))),
        entry("language/stringbinding", all(on("input"), changes(keys("7")))),
        entry("layout/anchorpane", changes(click("Submit"))), entry("layout/borderpane", changes(click("left"))), entry("layout/gridpane", changes(click("Help"))),
        entry("layout/hbox", all(on("input"), changes(keys("abc")))), entry("layout/tilepane", changes(click("button3"))), entry("layout/vbox", changes(click("Lunch"))),
        entry("media/advancedmedia", all(PLAYS, on(".hbox > .button:first-child"), so("[...page.querySelectorAll('video')].every(v => v.paused)", "the button pauses it"),
            click("Full Screen", 4000), so("!!page.fullscreenElement", "full screen"), click("Full Screen", 2500), so("!page.fullscreenElement && !!page.querySelector('#sample video')", "back in its place"))),
        entry("media/overlaymediaplayer", PLAYS), entry("media/streamingmediaplayer", all(PLAYS, on("#pause-button"), so("[...page.querySelectorAll('video')].every(v => v.paused)", "the button pauses it"))),
        entry("media/audioclip", at(-270, 0)),
        entry("scenegraph/advancedstage", all(click("Create a Stage", 600), shows("Close me"))),
        entry("scenegraph/events/gestureevent", changes(scroll(-120, -35))),
        entry("scenegraph/events/keyevent", all(on("input"), changes(keys("a")))),
        entry("scenegraph/events/keystrokemotion", all(at(0, -50), changes(keys("a")))),
        entry("scenegraph/events/mouseevent", changes(at(100, -50))),
        entry("scenegraph/events/multitouch", changes(drag("#sample .stack-pane .image-view", -50, -40))),
        entry("scenegraph/stage", changes(click("Create a Stage", 600))));

    private Acts() {}

    /** Null: there is nothing to do but look. */
    static Act of(String path) { return ALL.containsKey(path) ? ALL.get(path) : RUNNING.matcher(path).find() ? moves() : null; }
}
