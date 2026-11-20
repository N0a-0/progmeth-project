package gui;

import gui.screen.BaseScreen;
import gui.screen.GameOverScreen;
import gui.screen.GameScreen;
import gui.screen.MainMenuScreen;
import gui.screen.MulliganScreen;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import logic.character.ArmorUpPower;
import logic.character.Hero;
import logic.game.DeckFactory;
import logic.game.GameManager;
import logic.game.Player;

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
        show(new MainMenuScreen());
    }

    /** Creates two players with the pre-made deck and opens the mulligan of player 1. */
    public static void startNewGame() {
        // TODO: replace with real heroes and hero powers once they are decided.
        Player first = new Player("Player 1", new Hero("Hero 1", new ArmorUpPower()),
                DeckFactory.createStarterDeck());
        Player second = new Player("Player 2", new Hero("Hero 2", new ArmorUpPower()),
                DeckFactory.createStarterDeck());
        GameManager game = new GameManager(first, second);
        game.startGame();
        show(new MulliganScreen(game, 0));
    }

    public static void showMulligan(GameManager game, int playerIndex) {
        show(new MulliganScreen(game, playerIndex));
    }

    public static void showGame(GameManager game) {
        show(new GameScreen(game));
    }

    public static void showGameOver(GameManager game) {
        show(new GameOverScreen(game));
    }

    public static Stage getStage() {
        return stage;
    }
}
