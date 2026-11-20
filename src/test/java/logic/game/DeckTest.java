package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeckTest {

    @Test
    void starterDeckFollowsDeckRules() {
        Deck deck = DeckFactory.createStarterDeck();
        assertEquals(Deck.STANDARD_SIZE, deck.size());
    }

    @Test
    void threeCopiesOfACommonCardAreRejected() {
        List<Card> cards = List.of(CardLibrary.emberImp(), CardLibrary.emberImp(), CardLibrary.emberImp());
        assertThrows(IllegalArgumentException.class, () -> Deck.validate(cards, 3));
    }

    @Test
    void twoCopiesOfALegendaryAreRejected() {
        List<Card> cards = List.of(CardLibrary.stormLord(), CardLibrary.stormLord());
        assertThrows(IllegalArgumentException.class, () -> Deck.validate(cards, 2));
    }

    @Test
    void wrongSizeIsRejected() {
        List<Card> cards = new ArrayList<>(List.of(CardLibrary.emberImp()));
        assertThrows(IllegalArgumentException.class, () -> Deck.validate(cards, 30));
        assertDoesNotThrow(() -> Deck.validate(cards, 1));
    }
}
