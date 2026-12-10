package gui.screen;

import gui.SceneManager;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import logic.game.DeckDefinition;
import logic.game.GameSetup;
import logic.game.HeroDefinition;

import java.util.Map;

/**
 * A player chooses one of the two decks of the hero they picked.
 * After Player 1 the computer goes to Player 2; after Player 2 the game starts.
 */
public class DeckSelectScreen extends SelectionScreen<DeckDefinition> {

    private final GameSetup setup;
    private final int playerIndex;
    private final HeroDefinition hero;

    /**
     * @param setup       choices made so far; the player must have chosen a hero
     * @param playerIndex 0 for Player 1, 1 for Player 2
     */
    public DeckSelectScreen(GameSetup setup, int playerIndex) {
        super("deck-select", setup.getHero(playerIndex).getDecks(), setup.getDeck(playerIndex));
        this.setup = setup;
        this.playerIndex = playerIndex;
        this.hero = setup.getHero(playerIndex);
        init();
    }

    @Override
    protected String getTitleText() {
        return setup.getPlayerName(playerIndex) + " - Choose a " + hero.getName() + " Deck";
    }

    @Override
    protected String getHintText() {
        return "Each deck has 20 cards. Click a deck, then press Confirm.";
    }

    @Override
    protected Node buildOptionView(DeckDefinition deck) {
        StringBuilder list = new StringBuilder();
        for (Map.Entry<String, Integer> entry : deck.getCardCounts().entrySet()) {
            list.append(entry.getValue()).append("x  ").append(entry.getKey()).append('\n');
        }

        VBox box = new VBox(10,
                styledLabel(deck.getName(), "choice-title"),
                styledLabel(deck.getDescription(), "choice-text"),
                styledLabel(list.toString().trim(), "choice-cardlist"));
        box.setAlignment(Pos.TOP_CENTER);
        return box;
    }

    @Override
    protected void onConfirm(DeckDefinition deck) {
        setup.chooseDeck(playerIndex, deck);
        if (playerIndex + 1 < GameSetup.PLAYER_COUNT) {
            SceneManager.showHeroSelect(setup, playerIndex + 1, true);
        } else {
            SceneManager.startGame(setup);
        }
    }

    @Override
    protected void onBack() {
        SceneManager.showHeroSelect(setup, playerIndex, false);
    }
}
