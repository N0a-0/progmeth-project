package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the pre-made decks. Players do not build their own decks.
 */
public final class DeckFactory {

    private DeckFactory() {
        // Utility class, not meant to be instantiated.
    }

    /**
     * Starter deck: every collectible card at its maximum allowed copies
     * (2 for normal cards, 1 for legendary), trimmed to 30 cards.
     */
    public static Deck createStarterDeck() {
        List<Card> cards = new ArrayList<>();
        for (Card card : CardLibrary.collectibleCards()) {
            for (int i = 0; i < card.getRarity().getMaxCopies(); i++) {
                if (cards.size() < Deck.STANDARD_SIZE) {
                    cards.add(card.copy());
                }
            }
        }
        Deck.validate(cards, Deck.STANDARD_SIZE);
        return new Deck(cards);
    }
}
