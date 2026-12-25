package jfx2web.ensemble.shell;

import javafx.scene.input.KeyCode;

import static jfx2web.ensemble.shell.Look.*;

import javafx.scene.input.KeyCode;
import org.teavm.jso.dom.html.*;

/** The arrow keys go from a link to the nearest one in that direction: among the tiles, or at the side. */
final class Arrows {
    private Arrows() {}

    static boolean go(KeyCode way) {
        var page = HTMLDocument.current();
        var now = page.getActiveElement();
        if (now == null) return false;
        if ("search".equals(now.getId())) return way == KeyCode.DOWN && focus(page.querySelector("." + tile_.getClassName()));
        var links = now.getClassList().contains(tile_.getClassName()) ? "." + tile_.getClassName() : inSide(now) ? "." + side_.getClassName() + " a" : null;
        if (links == null) return false;
        var from = now.getBoundingClientRect();
        HTMLElement best = null;
        var least = Integer.MAX_VALUE;
        var all = page.querySelectorAll(links);
        for (var i = 0; i < all.getLength(); i++) {
            var other = all.item(i);
            var far = other == now ? -1 : distance(from, other.getBoundingClientRect(), way);
            if (far < 0 || far >= least) continue;
            least = far;
            best = other;
        }
        return focus(best);
    }

    /** Less than 0: not in that direction. */
    private static int distance(TextRectangle from, TextRectangle to, KeyCode way) {
        int right = to.getLeft() - from.getLeft(), down = to.getTop() - from.getTop();
        var sideways = way == KeyCode.LEFT || way == KeyCode.RIGHT;
        var along = switch (way) { case LEFT -> -right; case RIGHT -> right; case UP -> -down; default -> down; };
        var across = Math.abs(sideways ? down : right);
        return along < 4 || sideways && across > 40 ? -1 : along + 3 * across;
    }

    private static boolean inSide(HTMLElement at) {
        for (var i = at; i != null && i.getClassList() != null; i = i.getParentNode() instanceof HTMLElement up && up != HTMLDocument.current().getDocumentElement() ? up : null)
            if (i.getClassList().contains(side_.getClassName())) return true;
        return false;
    }

    private static boolean focus(HTMLElement found) {
        if (found == null) return false;
        found.focus();
        return true;
    }
}
