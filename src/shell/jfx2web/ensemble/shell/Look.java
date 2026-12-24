package jfx2web.ensemble.shell;

import static luvs.CssRules.*;
import static luvs.HtmlTag.*;
import static luvs.MQ.*;
import static luvs.P.*;
import static luvs.Selector.*;
import static luvs.V.*;

import luvs.*;

/** The classes of the shell and their styles. The build writes them into the page: the program does not carry them. */
enum Look implements CssClass {
    frame_, bar_, brand_, menu_, search_, side_, open_, category_, count_, sample_, here_, silent_, content_, hero_, keys_, tiles_, tile_, name_, badge_,
    crumbs_, about_, note_, hint_, stage_, waiting_, tools_, around_, columns_, source_, files_, chosen_, code_, line_, new_, was_, comment_, string_, word_, mark_;

    enum Ink implements CssVariable { ink, soft, edge, paper, ground, night, bright, link }

    /** Their names end in an underscore in Java only, because many of them are also names of tags. */
    @Override
    public String getClassName() { return name().substring(0, name().length() - 1); }

    public static void main(String[] args) { System.out.println(styles()); }

    static CssRules styles() { return rules(base(), bar(), side(), tiles(), sample(), code(), phone()); }

    private static CssRules base() {
        return rules(
            $root.____(Ink.ink.def("#1c2430"), Ink.soft.def("#526071"), Ink.edge.def("#d9dee5"), Ink.paper.def("#ffffff"), Ink.ground.def("#f5f7f9"), Ink.night.def("#020d24"), Ink.bright.def("#14e8cf"), Ink.link.def("#00707f")),
            $all.____(box_sizing(BORDER_BOX)),
            body.____(margin(0), prop("font", "15px/1.55 system-ui, sans-serif"), color(Ink.ink), background(Ink.ground)),
            a.____(color(Ink.link)),
            selector("h1").____(prop("font", "600 28px/1.2 system-ui, sans-serif"), margin(ZERO, ZERO, px(8)), prop("text-wrap", "balance")),
            selector("h2").____(prop("font", "600 19px/1.3 system-ui, sans-serif"), margin(px(32), ZERO, px(12))),
            selector("h2 a").____(color(Ink.ink), prop("text-decoration", "none")),
            selector("h2 a:hover").____(prop("text-decoration", "underline")),
            selector(":focus-visible").____(prop("outline", "3px solid #0a9fb0"), prop("outline-offset", "2px")),
            selector("#page:focus, h2:focus").____(prop("outline", "none")),
            frame_.____(display(GRID), prop("grid-template", "56px 1fr / 248px minmax(0, 1fr)"), prop("grid-template-areas", "'bar bar' 'side page'"), min_height(vh(100))),
            content_.____(prop("grid-area", "page"), padding(px(28), px(32), px(48)), max_width(px(1240)), width_("100%")),
            selector("footer").____(margin(px(48), ZERO, ZERO), padding(px(16), ZERO), border_top(px(1), SOLID, Ink.edge), font_size(px(13)), color(Ink.soft)));
    }

    private static CssRules bar() {
        return rules(
            bar_.____(prop("grid-area", "bar"), position(STICKY), top(0), z_index(20), display(FLEX), align_items(CENTER), gap(px(8)), padding(ZERO, px(16)), background(Ink.night), color(WHITE)),
            brand_.____(display(FLEX), align_items(CENTER), gap(px(10)), prop("font", "600 18px/1 system-ui, sans-serif"), color(WHITE), prop("text-decoration", "none"), prop("margin-right", "12px")),
            selector(".bar button, .tools button, .files button").____(prop("font", "inherit"), min_height(px(38)), min_width(px(38)), padding(ZERO, px(12)), border_radius(px(7)), prop("cursor", "pointer")),
            selector(".bar button").____(background("transparent"), color(WHITE), border(px(1), SOLID, "#3a4761")),
            selector(".bar button:hover").____(background("#17233f")),
            selector(".bar .search").____(prop("margin-left", "auto"), width_("min(340px, 45vw)"), height_("38px"), prop("font", "inherit"), padding(ZERO, px(14)), color(WHITE), background("#17233f"), border(px(1), SOLID, "#3a4761"), border_radius(px(7))),
            selector(".bar .search::placeholder").____(color("#aab6c9")),
            selector(".bar .menu").____(prop("display", "none")));
    }

    private static CssRules side() {
        return rules(
            side_.____(prop("grid-area", "side"), position(STICKY), top(px(56)), height_("calc(100vh - 56px)"), prop("overflow-y", "auto"), padding(px(16), px(10)), background(Ink.paper), border_right(px(1), SOLID, Ink.edge)),
            selector(".side a").____(display(FLEX), prop("justify-content", "space-between"), align_items(CENTER), min_height(px(34)), padding(px(4), px(12)), border_radius(px(6)), color(Ink.ink), prop("text-decoration", "none")),
            selector(".side a:hover").____(background(Ink.ground)),
            selector(".side a.category").____(font_weight(600)),
            selector(".side a.sample").____(prop("padding-left", "26px"), font_size(px(14)), min_height(px(30))),
            selector(".side a.here").____(background("#d8f5f1"), color("#00454e")),
            selector(".side a.silent").____(color(Ink.soft)),
            count_.____(prop("font", "400 12px/1 system-ui, sans-serif"), color(Ink.soft)));
    }

    private static CssRules tiles() {
        return rules(
            hero_.____(padding(px(28), px(32)), background(Ink.night), color("#dbe4f0"), border_radius(px(14))),
            selector(".hero h1").____(color(WHITE), font_size(px(34))),
            selector(".hero p").____(max_width(px(680)), margin(px(10), ZERO, ZERO)),
            selector("kbd").____(prop("font", "600 13px/1 ui-monospace, monospace"), padding(px(3), px(7)), border(px(1), SOLID, "#3a4761"), border_radius(px(5)), color(Ink.bright)),
            tiles_.____(display(GRID), prop("grid-template-columns", "repeat(auto-fill, minmax(178px, 1fr))"), gap(px(14))),
            tile_.____(position(RELATIVE), display(FLEX), flex_direction(COLUMN), background(Ink.paper), border(px(1), SOLID, Ink.edge), border_radius(px(10)), overflow(HIDDEN), color(Ink.ink), prop("text-decoration", "none"), prop("content-visibility", "auto"), prop("contain-intrinsic-size", "200px 180px")),
            selector(".tile:hover").____(prop("border-color", "#0a9fb0"), prop("box-shadow", "0 4px 14px rgb(2 13 36 / .12)")),
            selector(".tile img").____(display(BLOCK), width_("100%"), height_("auto"), prop("aspect-ratio", "206 / 152"), prop("object-fit", "contain"), background(Ink.paper)),
            selector(".tile .name").____(padding(px(9), px(12)), font_weight(500), border_top(px(1), SOLID, Ink.edge)),
            selector(".tile.silent img").____(opacity(0.45)),
            badge_.____(position(ABSOLUTE), top(px(8)), left(px(8)), padding(px(2), px(8)), font_size(px(12)), background("#fff4d6"), color("#6b4a00"), border_radius(px(5))));
    }

    private static CssRules sample() {
        return rules(
            crumbs_.____(margin(ZERO, ZERO, px(4)), font_size(px(14)), color(Ink.soft)),
            about_.____(margin(ZERO, ZERO, px(16)), max_width(px(760)), color(Ink.soft)),
            note_.____(margin(ZERO, ZERO, px(16)), padding(px(10), px(14)), max_width(px(760)), background("#fff4d6"), color("#5c4000"), border_radius(px(8))),
            hint_.____(margin(ZERO, ZERO, px(16)), padding(px(10), px(14)), max_width(px(760)), background("#e3f3f5"), color("#0b4650"), border_radius(px(8))),
            stage_.____(position(RELATIVE), height_("400px"), overflow(HIDDEN), background("#f4f4f4"), border(px(1), SOLID, Ink.edge), border_radius(px(10))),
            selector(".stage iframe").____(display(BLOCK), width_("100%"), height_("400px"), border(0), prop("transform-origin", "0 0")),
            waiting_.____(position(ABSOLUTE), prop("inset", "0"), margin(AUTO), opacity(0.5)),
            tools_.____(display(FLEX), prop("flex-wrap", "wrap"), align_items(CENTER), gap(px(14)), margin(px(12), ZERO, ZERO)),
            selector(".tools button, .files button").____(background(Ink.paper), color(Ink.ink), border(px(1), SOLID, Ink.edge)),
            selector(".tools button:hover, .files button:hover").____(prop("border-color", "#0a9fb0")),
            around_.____(display(FLEX), prop("flex-wrap", "wrap"), gap(px(4), px(20))),
            selector(".tools > :last-child:not(button)").____(prop("margin-left", "auto")),
            columns_.____(display(GRID), prop("grid-template-columns", "minmax(0, 1fr) 220px"), gap(px(32))),
            selector("aside ul").____(margin(0), padding(0), prop("list-style", "none")),
            selector("aside a").____(display(INLINE_BLOCK), padding(px(4), ZERO)));
    }

    private static CssRules code() {
        return rules(
            files_.____(display(FLEX), prop("flex-wrap", "wrap"), gap(px(6)), margin(px(12), ZERO)),
            selector(".files button.chosen").____(background(Ink.night), color(WHITE), prop("border-color", "transparent")),
            selector(".code > div").____(prop("font", "13px/1.55 ui-monospace, Consolas, monospace"), prop("tab-size", "4"), max_height(px(640)), overflow(AUTO), padding(px(12), ZERO), background(Ink.paper), border(px(1), SOLID, Ink.edge), border_radius(px(10))),
            line_.____(prop("white-space", "pre"), width_("max-content"), min_width(percent(100)), min_height(px(20)), padding(ZERO, px(16)), prop("border-left", "4px solid transparent")),
            selector(".line.new").____(background("#dcf7e6"), prop("border-left-color", "#1d9a58")),
            selector(".line.was").____(background("#fdeceb"), prop("border-left-color", "#d0605a"), prop("user-select", "none")),
            selector(".code summary").____(padding(px(2), px(16)), color(Ink.soft), prop("cursor", "pointer")),
            comment_.____(color("#5d6b7a")),
            string_.____(color("#8a4b00")),
            word_.____(color("#7a1fa2")),
            mark_.____(color("#00707f")));
    }

    private static CssRules phone() {
        return rules(
            media(max_width(px(1000)), columns_.____(prop("grid-template-columns", "minmax(0, 1fr)"), gap(0))),
            media(max_width(px(760)),
                frame_.____(prop("grid-template", "56px 1fr / minmax(0, 1fr)"), prop("grid-template-areas", "'bar' 'page'")),
                selector(".bar .menu").____(prop("display", "inline-block")),
                selector(".bar #do-back, .bar #do-forward").____(prop("display", "none")),
                selector(".bar .search").____(min_width(ZERO), prop("flex", "1")),
                selector(".brand span").____(prop("display", "none")),
                brand_.____(prop("margin-right", "0")),
                side_.____(prop("display", "none"), position(FIXED), prop("inset", "56px 0 0 0"), z_index(19), height_("auto")),
                selector(".side.open").____(prop("display", "block")),
                selector(".side a").____(min_height(px(44))),
                content_.____(padding(px(16), px(16), px(40))),
                hero_.____(padding(px(20))),
                selector(".hero h1").____(font_size(px(26))),
                keys_.____(prop("display", "none")),
                tiles_.____(prop("grid-template-columns", "repeat(2, minmax(0, 1fr))"), gap(px(10)))));
    }
}
