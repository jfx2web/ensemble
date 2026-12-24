package jfx2web.ensemble.build;

import static luvml.A.*;
import static luvml.E.*;

import luvx.Frag_I;

/** The HTML files: the shell's page, and one small page for each sample. */
final class Pages {
    private static final String ABOUT = "Ensemble, JavaFX's demo app, running in the browser: the original Java samples, with only their imports and file lookups changed.";

    private Pages() {}

    /** Shown until the shell runs, so that the first picture does not wait for it. */
    static Frag_I<?> shell(String look) {
        return html(lang("en"),
            head(
                meta(charset("utf-8")),
                meta(name("viewport"), content("width=device-width, initial-scale=1")),
                title("Ensemble, JavaFX's demo app, in jfx2web"),
                meta(name("description"), content(ABOUT)),
                meta(property("og:title"), content("Ensemble, JavaFX's demo app, in jfx2web")),
                meta(property("og:description"), content(ABOUT)),
                link(rel("icon"), href("favicon.png")),
                style(look),
                script(src("shell.js"), defer(), onload_("start([])"))),
            body(
                div(id("first"), class_("frame"),
                    header(class_("bar"), a(class_("brand"), href("./"), img(src("favicon.png"), alt(""), width("32"), height("32")), span("Ensemble"))),
                    nav(class_("side")),
                    div(class_("content"), p("JavaFX samples, running in your browser."))),
                noscript(p("The samples are Java programs compiled to JavaScript: they need it to run."))));
    }

    /** A sample's page is as deep as its path; its addresses count from the site's folder. */
    static Frag_I<?> sample(Example sample) {
        return html(lang("en"),
            head(
                meta(charset("utf-8")),
                base(href("../".repeat(sample.path.split("/").length))),
                meta(name("viewport"), content("width=device-width, initial-scale=1")),
                title(sample.name + ", a JavaFX sample in jfx2web"),
                link(rel("icon"), href("favicon.png")),
                script(src("run/" + sample.path + ".js"), defer(), onload_("start([])"))),
            body(styleAttr("margin:0;font:13px system-ui,sans-serif")));
    }

    private static Frag_I<?> onload_(String call) { return attr("onload", call); }
}
