package gui.screen;

import gui.Refreshable;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Base class of every screen. A screen is a StackPane so a full-screen
 * cover (e.g. "pass the computer to Player 2") can be placed on top of it.
 * Subclasses build their content in {@link #buildContent()}.
 */
public abstract class BaseScreen extends StackPane implements Refreshable {

    /** How long a banner stays fully visible, in seconds. */
    private static final double BANNER_HOLD_SECONDS = 1.6;
    private static final double BANNER_FADE_SECONDS = 0.3;

    private VBox cover;
    private Node banner;
    private SequentialTransition bannerAnimation;

    /** @param styleClass CSS class of this screen (added next to "screen") */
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

    /** Removes the cover, if one is shown. */
    protected void hideCover() {
        if (cover != null) {
            getChildren().remove(cover);
            cover = null;
        }
    }

    /**
     * Shows a short message across the middle of the screen that fades out
     * by itself. It has no button and does not block clicks, so the player
     * can start acting immediately.
     */
    protected void showBanner(String title, String subtitle) {
        hideBanner();
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("banner-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("banner-subtitle");

        VBox box = new VBox(4, titleLabel, subtitleLabel);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("banner");
        box.setMaxHeight(Region.USE_PREF_SIZE);
        box.setMouseTransparent(true);
        box.setOpacity(0);
        banner = box;
        getChildren().add(box);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(BANNER_FADE_SECONDS), box);
        fadeIn.setToValue(1);
        PauseTransition hold = new PauseTransition(Duration.seconds(BANNER_HOLD_SECONDS));
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(BANNER_FADE_SECONDS), box);
        fadeOut.setToValue(0);

        bannerAnimation = new SequentialTransition(fadeIn, hold, fadeOut);
        bannerAnimation.setOnFinished(event -> {
            getChildren().remove(box);
            if (banner == box) {
                banner = null;
            }
        });
        bannerAnimation.play();
    }

    /** Stops and removes the banner, if one is shown. */
    protected void hideBanner() {
        if (bannerAnimation != null) {
            bannerAnimation.stop();
            bannerAnimation = null;
        }
        if (banner != null) {
            getChildren().remove(banner);
            banner = null;
        }
    }
}
