package logic.game;

import logic.card.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cards in a player's hand. Holds at most 10 cards.
 */
public class Hand {

    public static final int MAX_SIZE = 10;

    private final List<Card> cards = new ArrayList<>();

    /**
     * Adds a card to the hand.
     *
     * @return false if the hand is full (the card is burned)
     */
    public boolean add(Card card) {
        if (isFull()) {
            return false;
        }
        cards.add(card);
        return true;
    }

    public boolean remove(Card card) {
        return cards.remove(card);
    }

    public boolean contains(Card card) {
        return cards.contains(card);
    }

    public boolean isFull() {
        return cards.size() >= MAX_SIZE;
    }

    public int size() {
        return cards.size();
    }

    /** @return read-only view of the cards */
    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }
}
