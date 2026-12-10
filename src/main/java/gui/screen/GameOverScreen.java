package gui.screen;

import gui.SceneManager;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import logic.game.GameManager;
import logic.game.Player;

/**
 * Shows the winner and lets the players start again.
 */
public class GameOverScreen extends BaseScreen {

    private final GameManager game;

    /** @param game the finished game */
    public GameOverScreen(GameManager game) {
        super("game-over");
        this.game = game;
        init();
    }

    @Override
    protected Node buildContent() {
        Player winner = game.getWinner();
        Label title = new Label(winner == null ? "Draw!" : winner.getName() + " wins!");
        title.getStyleClass().add("title");
        Label turns = new Label("Game lasted " + game.getTurnNumber() + " turns");
        turns.getStyleClass().add("subtitle");

        Button again = new Button("Play Again");
        again.getStyleClass().add("primary-button");
        again.setOnAction(event -> SceneManager.startNewGame());

        Button menu = new Button("Main Menu");
        menu.getStyleClass().add("secondary-button");
        menu.setOnAction(event -> SceneManager.showMainMenu());

        VBox box = new VBox(18, title, turns, again, menu);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}
