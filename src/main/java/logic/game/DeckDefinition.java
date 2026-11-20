package logic.game;

import logic.card.Card;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * A pre-made deck a player can choose. It stores a recipe instead of cards,
 * so every game gets brand new card objects.
 */
public class DeckDefinition {

    private final String name;
    private final String description;
    private final Supplier<List<Card>> cardSupplier;

    public DeckDefinition(String name, String description, Supplier<List<Card>> cardSupplier) {
        this.name = name;
        this.description = description;
        this.cardSupplier = cardSupplier;
    }

    /**
     * Builds a new deck from the recipe and checks the deck building rules.
     *
     * @throws IllegalArgumentException if the recipe breaks a deck rule
     */
    public Deck createDeck() {
        List<Card> cards = cardSupplier.get();
        Deck.validate(cards, Deck.STANDARD_SIZE);
        return new Deck(cards);
    }

    /** @return card name -> number of copies, in the order the cards were added */
    public Map<String, Integer> getCardCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Card card : cardSupplier.get()) {
            counts.merge(card.getName(), 1, Integer::sum);
        }
        return counts;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return name;
    }
}
