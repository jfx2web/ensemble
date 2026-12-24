package jfx2web.ensemble.check;

import com.fasterxml.jackson.databind.JsonNode;

/** A hand on the sample that runs in the shell: finds things by their text or selector and uses the real mouse and keys. */
final class Hand {
    final Tab tab;

    Hand(Tab tab) { this.tab = tab; }

    /** An expression that sees the sample's page as {@code page}. */
    JsonNode ask(String expression) {
        return tab.ask("(() => { const frame = document.querySelector('.stage iframe'); if (!frame || !frame.contentDocument) return null; const page = frame.contentDocument; return " + expression + "; })()");
    }

    boolean is(String expression) { return ask(expression).asBoolean(); }

    /** The middle of the smallest shown element with this text, or of the last one of a selector; null when there is none. */
    double[] place(String text, String selector) {
        var found = ask("(() => { const all = [...page.querySelectorAll(" + quote(selector == null ? "body *" : selector) + ")].filter(e => " + (text == null ? "true" : "e.textContent.trim() === " + quote(text))
            + " && page.defaultView.getComputedStyle(e).visibility !== 'hidden').reverse(); for (const e of all) { let r = e.getBoundingClientRect(); if (r.width <= 0 || r.height <= 0) continue; "
            + "let o = frame.getBoundingClientRect(), s = o.width / frame.offsetWidth, y = o.y + (r.y + r.height / 2) * s; "
            + "if (y < 60 || y > innerHeight - 10) { window.scrollBy(0, y - innerHeight / 2); o = frame.getBoundingClientRect(); } "
            + "return [o.x + (r.x + r.width / 2) * s, o.y + (r.y + r.height / 2) * s]; } return null; })()");
        return found.isArray() ? new double[] { found.get(0).asDouble(), found.get(1).asDouble() } : null;
    }

    static String quote(String text) { return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; }

    boolean click(String text, String selector) {
        var at = place(text, selector);
        if (at != null) tab.press(at[0], at[1]);
        return at != null;
    }

    /** A point given from the middle of the sample's area. */
    double[] middle(double right, double down) {
        var at = tab.ask("(() => { let r = document.querySelector('.stage').getBoundingClientRect(); window.scrollBy(0, r.y + r.height / 2 - innerHeight / 2); r = document.querySelector('.stage').getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; })()");
        return new double[] { at.get(0).asDouble() + right, at.get(1).asDouble() + down };
    }

    /** Whether the picture changes by itself. */
    boolean moves(int milliseconds) {
        var before = tab.picture();
        Tab.sleep(milliseconds);
        if (!tab.picture().equals(before)) return true;
        Tab.sleep(milliseconds * 3);
        return !tab.picture().equals(before);
    }
}
