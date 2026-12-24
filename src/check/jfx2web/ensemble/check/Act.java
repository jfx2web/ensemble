package jfx2web.ensemble.check;

import static jfx2web.ensemble.check.Tab.sleep;

/** Something a user does with a sample. Answers null, or what went wrong. */
interface Act {
    String on(Hand hand);

    static Act all(Act... acts) {
        return hand -> {
            for (var act : acts) if (act.on(hand) instanceof String wrong) return wrong;
            return null;
        };
    }

    /** The picture is another one afterwards. */
    static Act changes(Act act) {
        return hand -> {
            hand.middle(0, 0);
            sleep(150);
            var before = hand.tab.picture();
            var wrong = act.on(hand);
            return wrong != null ? wrong : hand.tab.picture().equals(before) ? "nothing changed" : null;
        };
    }

    static Act wait(int milliseconds) {
        return hand -> {
            sleep(milliseconds);
            return null;
        };
    }

    static Act moves() { return hand -> hand.moves(400) ? null : "nothing moves"; }
    static Act shows(String text) { return hand -> hand.place(text, null) == null ? "no " + text : null; }
    static Act so(String expression, String name) { return hand -> hand.is(expression) ? null : "not so: " + name; }
    static Act soon(String expression, int milliseconds, String name) {
        return hand -> {
            for (var end = System.currentTimeMillis() + milliseconds; System.currentTimeMillis() < end; sleep(200)) if (hand.is(expression)) return null;
            return "not so: " + name;
        };
    }

    static Act click(String text) { return click(text, 300); }
    static Act click(String text, int wait) { return then(hand -> hand.click(text, null) ? null : "nothing to click: " + text, wait); }
    static Act on(String selector) { return then(hand -> hand.click(null, selector) ? null : "no " + selector, 300); }
    static Act at(double right, double down) { return then(hand -> { var p = hand.middle(right, down); hand.tab.press(p[0], p[1]); return null; }, 300); }
    /** The mouse wheel over a point given from the middle. */
    static Act scroll(double right, double down) {
        return then(hand -> {
            var p = hand.middle(right, down);
            hand.tab.mouse("mouseMoved", p[0], p[1], 0);
            hand.tab.send("Input.dispatchMouseEvent", "type", "mouseWheel", "x", p[0], "y", p[1], "deltaX", 0, "deltaY", 40);
            return null;
        }, 300);
    }

    static Act keys(String... names) { return then(hand -> { for (var name : names) hand.tab.key(name); return null; }, 250); }

    static Act drag(String selector, double right, double down) {
        return then(hand -> {
            var p = hand.place(null, selector);
            if (p == null) return "no " + selector;
            hand.tab.drag(p[0], p[1], p[0] + right, p[1] + down);
            return null;
        }, 300);
    }

    static Act hover(String text) {
        return then(hand -> {
            var p = hand.place(text, null);
            if (p == null) return "no " + text;
            hand.tab.mouse("mouseMoved", p[0], p[1], 0);
            return null;
        }, 300);
    }

    private static Act then(Act act, int wait) { return all(act, wait(wait)); }
}
