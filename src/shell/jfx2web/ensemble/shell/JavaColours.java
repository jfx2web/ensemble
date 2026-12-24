package jfx2web.ensemble.shell;

import static jfx2web.ensemble.shell.Look.*;
import static luvml.A.*;
import static luvml.E.*;

import java.util.*;
import luvml.Frags;
import luvx.Frag_I;

/** Splits lines of Java into words, strings and comments. A comment may go on over lines. */
final class JavaColours {
    private static final Set<String> WORDS = new HashSet<>(Arrays.asList(("abstract assert boolean break byte case catch char class const continue default do double else enum extends "
        + "false final finally float for if implements import instanceof int interface long native new null package private protected public return short static super switch "
        + "synchronized this throw throws transient true try var void volatile while").split(" ")));
    private boolean comment;

    /** How many lines the licence at the top of a file has. */
    int licence(List<String> lines) {
        if (lines.isEmpty() || !lines.get(0).startsWith(" /*") || lines.get(0).startsWith(" /**")) return 0;
        for (var i = 0; i < lines.size(); i++) if (lines.get(i).contains("*/")) return i + 1;
        return 0;
    }

    /** A line after its sign: blank, + for new, - for what it was. */
    Frag_I<?> line(String signed) {
        var sign = signed.isEmpty() ? ' ' : signed.charAt(0);
        var text = signed.isEmpty() ? "" : signed.substring(1);
        var before = comment;
        var words = words(text);
        if (sign == '-') comment = before;
        var look = sign == '+' ? new_ : sign == '-' ? was_ : null;
        return div(class_(line_.getClassName()), Frags.if_(look != null, () -> class_(look.getClassName())), words);
    }

    private Frag_I<?> words(String text) {
        var all = Frags.frags();
        int from = 0, i = 0;
        while (i < text.length()) {
            var c = text.charAt(i);
            var end = i;
            Look look = null;
            if (comment || text.startsWith("/*", i)) {
                var close = text.indexOf("*/", comment ? i : i + 2);
                comment = close < 0;
                end = close < 0 ? text.length() : close + 2;
                look = comment_;
            } else if (text.startsWith("//", i)) {
                end = text.length();
                look = comment_;
            } else if (c == '"' || c == '\'') {
                end = i + 1;
                while (end < text.length() && text.charAt(end) != c) end += text.charAt(end) == '\\' ? 2 : 1;
                end = Math.min(text.length(), end + 1);
                look = string_;
            } else if (Character.isLetter(c) || c == '@' || c == '_') {
                end = i + 1;
                while (end < text.length() && (Character.isLetterOrDigit(text.charAt(end)) || text.charAt(end) == '_')) end++;
                look = c == '@' ? mark_ : WORDS.contains(text.substring(i, end)) ? word_ : null;
            } else if (Character.isDigit(c)) {
                end = i + 1;
                while (end < text.length() && (Character.isLetterOrDigit(text.charAt(end)) || text.charAt(end) == '.')) end++;
                look = string_;
            }
            if (look == null) {
                i = Math.max(end, i + 1);
                continue;
            }
            if (from < i) all.____(text.substring(from, i));
            all.____(span(class_(look.getClassName()), text.substring(i, end)));
            from = i = end;
        }
        if (from < text.length()) all.____(text.substring(from));
        return all;
    }
}
