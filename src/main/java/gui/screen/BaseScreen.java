package gui.screen;

import gui.Refreshable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Base class of every screen. A screen is a StackPane so a full-screen
 * cover (e.g. "pass the computer to Player 2") can be placed on top of it.
 * Subclasses build their content in {@link #buildContent()}.
 */
public abstract class BaseScreen extends StackPane implements Refreshable {

    private VBox cover;

    protected BaseScreen(String styleClass) {
        getStyleClass().addAll("screen", styleClass);
    }

    /** Builds the main layout of the screen. Called once by {@link #init()}. */
    protected abstract Node buildContent();

    /** Subclasses call this at the end of their constructor. */
    protected final void init() {
        getChildren().add(buildContent());
    }

    @Override
    public void refresh() {
        // Default: nothing to update. Screens with game state override this.
    }

    /**
     * Covers the whole screen with a message and one button.
     * Used for hot-seat play so the next player does not see the other hand.
     */
    protected void showCover(String message, String buttonText, Runnable onContinue) {
        hideCover();
        Label label = new Label(message);
        label.getStyleClass().add("cover-text");
        label.setWrapText(true);
        Button button = new Button(buttonText);
        button.getStyleClass().add("primary-button");
        button.setOnAction(event -> {
            hideCover();
            if (onContinue != null) {
                onContinue.run();
            }
        });
        cover = new VBox(24, label, button);
        cover.setAlignment(Pos.CENTER);
        cover.getStyleClass().add("cover");
        getChildren().add(cover);
    }

    protected void hideCover() {
        if (cover != null) {
            getChildren().remove(cover);
            cover = null;
        }
    }
}
