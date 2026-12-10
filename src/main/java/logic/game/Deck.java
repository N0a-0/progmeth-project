package logic.game;

import logic.card.Card;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

/**
 * A player's deck. The top of the deck is the end of the internal list.
 */
public class Deck {

    /** Number of cards in every deck. */
    public static final int STANDARD_SIZE = 20;

    private final List<Card> cards;

    /**
     * Creates a deck from a copy of the given list.
     * The last card in the list is the top of the deck.
     *
     * @param cards the cards of the deck
     */
    public Deck(List<Card> cards) {
        this.cards = new ArrayList<>(cards);
    }

    /**
     * Checks deck building rules: exact size, at most 2 copies of a card
     * with the same name (1 for legendary).
     *
     * @throws IllegalArgumentException if a rule is broken
     */
    public static void validate(List<Card> cards, int requiredSize) {
        if (cards.size() != requiredSize) {
            throw new IllegalArgumentException(
                    "Deck must have " + requiredSize + " cards but has " + cards.size());
        }
        Map<String, Integer> copies = new HashMap<>();
        for (Card card : cards) {
            int count = copies.merge(card.getName(), 1, Integer::sum);
            if (count > card.getRarity().getMaxCopies()) {
                throw new IllegalArgumentException("Too many copies of " + card.getName());
            }
        }
    }

    /** @return the top card, or {@code null} if the deck is empty */
    public Card draw() {
        if (cards.isEmpty()) {
            return null;
        }
        return cards.removeLast();
    }

    /**
     * Removes and returns the card closest to the top that matches the condition.
     *
     * @return the matching card, or {@code null} if no card matches
     */
    public Card drawFirst(Predicate<Card> condition) {
        for (int i = cards.size() - 1; i >= 0; i--) {
            if (condition.test(cards.get(i))) {
                return cards.remove(i);
            }
        }
        return null;
    }

    /**
     * Shuffles the deck.
     *
     * @param random random source (a seeded one gives the same order in tests)
     */
    public void shuffle(Random random) {
        Collections.shuffle(cards, random);
    }

    /** Puts cards back into the deck and shuffles (used by mulligan). */
    public void returnAndShuffle(Collection<Card> returned, Random random) {
        cards.addAll(returned);
        shuffle(random);
    }

    /** @return true if no cards are left */
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /** @return number of cards left in the deck */
    public int size() {
        return cards.size();
    }
}
