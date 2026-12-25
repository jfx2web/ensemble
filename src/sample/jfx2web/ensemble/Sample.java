package jfx2web.ensemble;

import javafx.scene.Parent;

import javafx.scene.Parent;

/** What Ensemble calls on a sample: createContent, then play and, on leaving, stop. */
public record Sample(Content content, Action play, Action stop) {
    public interface Content { Parent make() throws Exception; }
    public interface Action { void run() throws Exception; }
}
