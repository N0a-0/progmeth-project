package gui.screen;

import gui.SceneManager;
import gui.component.CardView;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import logic.card.Card;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Mulligan for one player: click cards to mark them for replacement,
 * then confirm. Player 1 goes first, then Player 2, then the game starts.
 */
public class MulliganScreen extends BaseScreen {

    private final GameManager game;
    private final int playerIndex;
    private final Player player;
    private final List<Card> toReplace = new ArrayList<>();
    private final HBox cardRow = new HBox(14);
    private final Label message = new Label();

    /**
     * Builds the mulligan of one player and covers it until that player is ready,
     * so the other player cannot see the hand.
     *
     * @param game        the started game
     * @param playerIndex 0 for Player 1, 1 for Player 2
     */
    public MulliganScreen(GameManager game, int playerIndex) {
        super("mulligan");
        this.game = game;
        this.playerIndex = playerIndex;
        this.player = game.getPlayer(playerIndex);
        init();
        showCover(player.getName() + ", get ready for your mulligan", "I'm ready", null);
    }

    @Override
    protected Node buildContent() {
        Label title = new Label(player.getName() + " - Mulligan");
        title.getStyleClass().add("title");
        Label hint = new Label("Click the cards you want to replace (once only), then confirm.");
        hint.getStyleClass().add("subtitle");

        cardRow.setAlignment(Pos.CENTER);

        Button confirm = new Button("Confirm");
        confirm.getStyleClass().add("primary-button");
        confirm.setOnAction(event -> confirm());

        message.getStyleClass().add("message");

        VBox box = new VBox(24, title, hint, cardRow, confirm, message);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    @Override
    public void refresh() {
        cardRow.getChildren().clear();
        for (Card card : player.getHand().getCards()) {
            CardView view = new CardView(card);
            view.setMarked(toReplace.contains(card));
            view.setOnMouseClicked(event -> toggle(card));
            cardRow.getChildren().add(view);
        }
    }

    private void toggle(Card card) {
        if (!toReplace.remove(card)) {
            toReplace.add(card);
        }
        refresh();
    }

    private void confirm() {
        try {
            game.mulligan(player, toReplace);
        } catch (InvalidActionException e) {
            message.setText(e.getMessage());
            return;
        }
        if (playerIndex == 0) {
            SceneManager.showMulligan(game, 1);
        } else {
            SceneManager.showGame(game);
        }
    }
}
