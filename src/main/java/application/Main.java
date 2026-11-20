package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import logic.card.Card;
import logic.card.PlayContext;
import logic.character.ArmorUpPower;
import logic.character.Hero;
import logic.game.DeckFactory;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

import java.util.List;

/**
 * Temporary starter window used to check that the game logic runs.
 * It will be replaced by the real game screens later.
 */
public class Main extends Application {

    private GameManager game;
    private final Label statusLabel = new Label();
    private final Label messageLabel = new Label();
    private final ListView<Card> handView = new ListView<>();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Player first = new Player("Player 1", new Hero("Hero 1", new ArmorUpPower()),
                DeckFactory.createStarterDeck());
        Player second = new Player("Player 2", new Hero("Hero 2", new ArmorUpPower()),
                DeckFactory.createStarterDeck());
        game = new GameManager(first, second);
        game.startGame();
        try {
            // Skip the mulligan for now: both players keep their hands.
            game.mulligan(first, List.of());
            game.mulligan(second, List.of());
        } catch (InvalidActionException e) {
            messageLabel.setText(e.getMessage());
        }

        Button playButton = new Button("Play selected card");
        playButton.setOnAction(event -> playSelectedCard());
        Button endTurnButton = new Button("End Turn");
        endTurnButton.setOnAction(event -> endTurn());

        HBox buttons = new HBox(10, playButton, endTurnButton);
        buttons.setAlignment(Pos.CENTER);
        VBox top = new VBox(8, statusLabel, messageLabel);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setTop(top);
        root.setCenter(handView);
        root.setBottom(buttons);
        BorderPane.setMargin(handView, new Insets(10, 0, 10, 0));

        refresh();
        stage.setTitle("Progmeth Card Game");
        stage.setScene(new Scene(root, 600, 450));
        stage.show();
    }

    private void playSelectedCard() {
        Card card = handView.getSelectionModel().getSelectedItem();
        if (card == null) {
            messageLabel.setText("Select a card first");
            return;
        }
        try {
            // Starter window: targeted spells hit the enemy hero, no sacrifices.
            Player enemy = game.getOpponentOf(game.getCurrentPlayer());
            game.playCard(card, PlayContext.withTarget(enemy.getHero()));
            messageLabel.setText("Played " + card.getName());
        } catch (InvalidActionException e) {
            messageLabel.setText(e.getMessage());
        }
        refresh();
    }

    private void endTurn() {
        try {
            game.endTurn();
            messageLabel.setText("");
        } catch (InvalidActionException e) {
            messageLabel.setText(e.getMessage());
        }
        refresh();
    }

    private void refresh() {
        Player current = game.getCurrentPlayer();
        Player enemy = game.getOpponentOf(current);
        String text = "Turn " + game.getTurnNumber() + " - " + current.getName()
                + "\nYou:   HP " + current.getHero().getHealth()
                + "  Armor " + current.getHero().getArmor()
                + "  Mana " + current.getMana().getAvailable() + "/" + current.getMana().getCrystals()
                + "  Board " + current.getBoard().getMinions()
                + "\nEnemy: HP " + enemy.getHero().getHealth()
                + "  Armor " + enemy.getHero().getArmor()
                + "  Board " + enemy.getBoard().getMinions();
        if (game.isGameOver()) {
            Player winner = game.getWinner();
            text += "\nGAME OVER - " + (winner == null ? "Draw" : winner.getName() + " wins");
        }
        statusLabel.setText(text);
        handView.getItems().setAll(current.getHand().getCards());
    }
}
