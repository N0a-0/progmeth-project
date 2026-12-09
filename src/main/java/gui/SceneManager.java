package gui;

import gui.screen.BaseScreen;
import gui.screen.DeckSelectScreen;
import gui.screen.GameOverScreen;
import gui.screen.GameScreen;
import gui.screen.HeroSelectScreen;
import gui.screen.MainMenuScreen;
import gui.screen.MulliganScreen;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import logic.game.GameManager;
import logic.game.GameSetup;

import java.net.URL;

/**
 * Owns the single window and swaps between screens.
 * One Scene is reused; only its root node changes, so the window
 * keeps its size and the stylesheet is loaded once.
 */
public final class SceneManager {

    public static final double WIDTH = 1280;
    public static final double HEIGHT = 760;
    private static final String STYLESHEET = "/css/style.css";

    private static Stage stage;
    private static Scene scene;

    private SceneManager() {
        // Utility class, not meant to be instantiated.
    }

    /** Must be called once from Application.start before any show method. */
    public static void init(Stage primaryStage) {
        stage = primaryStage;
        scene = new Scene(new StackPane(), WIDTH, HEIGHT);
        URL css = SceneManager.class.getResource(STYLESHEET);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("Stylesheet not found: " + STYLESHEET);
        }
        // Every button in the game makes a click sound, so screens do not need to do it themselves.
        scene.addEventFilter(ActionEvent.ACTION, event -> SoundManager.play(SoundManager.Sfx.CLICK));
        // Press M on any screen to mute or unmute.
        scene.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.M) {
                SoundManager.toggleMute();
            }
        });
        stage.setScene(scene);
    }

    /** Replaces the current screen. */
    public static void show(BaseScreen screen) {
        if (scene == null) {
            throw new IllegalStateException("SceneManager.init() was not called");
        }
        scene.setRoot(screen);
        screen.refresh();
    }

    public static void showMainMenu() {
        SoundManager.playMusic(SoundManager.Music.MENU);
        show(new MainMenuScreen());
    }

    /**
     * Starts the pre-game setup: Player 1 chooses hero and deck,
     * then Player 2 does the same, then the mulligan begins.
     */
    public static void startNewGame() {
        SoundManager.playMusic(SoundManager.Music.MENU);
        showHeroSelect(new GameSetup(), 0, false);
    }

    public static void showHeroSelect(GameSetup setup, int playerIndex, boolean showHandoverCover) {
        show(new HeroSelectScreen(setup, playerIndex, showHandoverCover));
    }

    public static void showDeckSelect(GameSetup setup, int playerIndex) {
        show(new DeckSelectScreen(setup, playerIndex));
    }

    /** Both players have chosen: build the game and open the mulligan of Player 1. */
    public static void startGame(GameSetup setup) {
        GameManager game = setup.createGame();
        game.startGame();
        show(new MulliganScreen(game, 0));
    }

    public static void showMulligan(GameManager game, int playerIndex) {
        show(new MulliganScreen(game, playerIndex));
    }

    public static void showGame(GameManager game) {
        SoundManager.playMusic(SoundManager.Music.BATTLE);
        show(new GameScreen(game));
    }

    public static void showGameOver(GameManager game) {
        SoundManager.stopMusic();
        // A draw has no winner, so there is nothing to celebrate.
        if (game.getWinner() != null) {
            SoundManager.play(SoundManager.Sfx.VICTORY);
        }
        show(new GameOverScreen(game));
    }

    public static Stage getStage() {
        return stage;
    }
}
