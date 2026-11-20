package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Builds the pre-made decks. Players do not build their own decks.
 */
public final class DeckFactory {

    private DeckFactory() {
        // Utility class, not meant to be instantiated.
    }

    /**
     * Starter deck of {@link Deck#STANDARD_SIZE} cards with a mix of
     * minions (including blood-cost ones), spells and a weapon.
     */
    public static Deck createStarterDeck() {
        List<Card> cards = new ArrayList<>();
        // Cheap minions
        addCopies(cards, CardLibrary::emberImp, 2);
        addCopies(cards, CardLibrary::boneRat, 2);
        addCopies(cards, CardLibrary::ironSquire, 2);
        addCopies(cards, CardLibrary::swiftRaider, 2);
        addCopies(cards, CardLibrary::graveHound, 2);
        addCopies(cards, CardLibrary::stoneGuardian, 2);
        // Blood cost minions
        addCopies(cards, CardLibrary::bloodWraith, 1);
        addCopies(cards, CardLibrary::bloodColossus, 1);
        addCopies(cards, CardLibrary::ancientBloodKing, 1);
        // Spells and weapon
        addCopies(cards, CardLibrary::fireBolt, 2);
        addCopies(cards, CardLibrary::healingLight, 1);
        addCopies(cards, CardLibrary::arcaneInsight, 1);
        addCopies(cards, CardLibrary::rustyBlade, 1);

        Deck.validate(cards, Deck.STANDARD_SIZE);
        return new Deck(cards);
    }

    private static void addCopies(List<Card> cards, Supplier<? extends Card> maker, int copies) {
        for (int i = 0; i < copies; i++) {
            cards.add(maker.get());
        }
    }
}
