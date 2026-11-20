package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Card lists of the pre-made decks. Players do not build their own decks;
 * each hero in {@link HeroRoster} offers two of these lists.
 * Every list has exactly {@link Deck#STANDARD_SIZE} cards.
 */
public final class DeckFactory {

    private DeckFactory() {
        // Utility class, not meant to be instantiated.
    }

    /** Starter deck, used by tests. */
    public static Deck createStarterDeck() {
        List<Card> cards = starterCards();
        Deck.validate(cards, Deck.STANDARD_SIZE);
        return new Deck(cards);
    }

    /** Balanced mix of minions (including blood-cost ones), spells and a weapon. */
    public static List<Card> starterCards() {
        return new CardList()
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::boneRat, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::swiftRaider, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::stoneGuardian, 2)
                .add(CardLibrary::bloodWraith, 1)
                .add(CardLibrary::bloodColossus, 1)
                .add(CardLibrary::ancientBloodKing, 1)
                .add(CardLibrary::fireBolt, 2)
                .add(CardLibrary::healingLight, 1)
                .add(CardLibrary::arcaneInsight, 1)
                .add(CardLibrary::rustyBlade, 1)
                .build();
    }

    // ---------------- Squealer (minions + sacrifice) ----------------

    /** 19 minions + 1 draw spell: every blood-cost minion at full copies. */
    public static List<Card> squealerBloodFeast() {
        return new CardList()
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::riverScout, 2)
                .add(CardLibrary::boneRat, 2)
                .add(CardLibrary::swiftRaider, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::stoneGuardian, 2)
                .add(CardLibrary::bloodWraith, 2)
                .add(CardLibrary::bloodColossus, 2)
                .add(CardLibrary::ancientBloodKing, 1)
                .add(CardLibrary::arcaneInsight, 1)
                .build();
    }

    /** Many 1-2 mana minions and Deathrattles (Grave Hound leaves a pup to sacrifice). */
    public static List<Card> squealerSacrificeSwarm() {
        return new CardList()
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::riverScout, 2)
                .add(CardLibrary::boneRat, 2)
                .add(CardLibrary::swiftRaider, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::bloodWraith, 2)
                .add(CardLibrary::bloodColossus, 2)
                .add(CardLibrary::ancientBloodKing, 1)
                .add(CardLibrary::arcaneInsight, 2)
                .add(CardLibrary::healingLight, 1)
                .build();
    }

    // ---------------- Iron Knight ----------------

    public static List<Card> knightShieldWall() {
        return new CardList()
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::riverScout, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::stoneGuardian, 2)
                .add(CardLibrary::bloodWraith, 2)
                .add(CardLibrary::stormLord, 1)
                .add(CardLibrary::stoneSkin, 2)
                .add(CardLibrary::healingLight, 2)
                .add(CardLibrary::arcaneInsight, 1)
                .add(CardLibrary::rustyBlade, 2)
                .build();
    }

    public static List<Card> knightIronCharge() {
        return new CardList()
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::riverScout, 2)
                .add(CardLibrary::boneRat, 2)
                .add(CardLibrary::swiftRaider, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::stoneGuardian, 1)
                .add(CardLibrary::stormLord, 1)
                .add(CardLibrary::fireBolt, 2)
                .add(CardLibrary::stoneSkin, 2)
                .add(CardLibrary::rustyBlade, 2)
                .build();
    }

    // ---------------- Flame Mage ----------------

    public static List<Card> mageFireStorm() {
        return new CardList()
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::riverScout, 2)
                .add(CardLibrary::boneRat, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::stoneGuardian, 2)
                .add(CardLibrary::stormLord, 1)
                .add(CardLibrary::fireBolt, 2)
                .add(CardLibrary::arcaneInsight, 2)
                .add(CardLibrary::healingLight, 2)
                .add(CardLibrary::stoneSkin, 1)
                .build();
    }

    public static List<Card> mageArcaneControl() {
        return new CardList()
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::stoneGuardian, 2)
                .add(CardLibrary::bloodWraith, 2)
                .add(CardLibrary::bloodColossus, 1)
                .add(CardLibrary::ancientBloodKing, 1)
                .add(CardLibrary::fireBolt, 2)
                .add(CardLibrary::arcaneInsight, 2)
                .add(CardLibrary::healingLight, 2)
                .add(CardLibrary::stoneSkin, 2)
                .build();
    }

    // ---------------- Shadow Hunter ----------------

    public static List<Card> hunterRush() {
        return new CardList()
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::riverScout, 2)
                .add(CardLibrary::boneRat, 2)
                .add(CardLibrary::swiftRaider, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::bloodWraith, 2)
                .add(CardLibrary::stormLord, 1)
                .add(CardLibrary::fireBolt, 2)
                .add(CardLibrary::arcaneInsight, 1)
                .add(CardLibrary::rustyBlade, 2)
                .build();
    }

    public static List<Card> hunterBeastPack() {
        return new CardList()
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::boneRat, 2)
                .add(CardLibrary::swiftRaider, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::stoneGuardian, 2)
                .add(CardLibrary::bloodWraith, 2)
                .add(CardLibrary::stormLord, 1)
                .add(CardLibrary::ancientBloodKing, 1)
                .add(CardLibrary::fireBolt, 2)
                .add(CardLibrary::healingLight, 2)
                .build();
    }

    /** Small helper to write deck lists as "card x copies". */
    private static final class CardList {
        private final List<Card> cards = new ArrayList<>();

        CardList add(Supplier<? extends Card> maker, int copies) {
            for (int i = 0; i < copies; i++) {
                cards.add(maker.get());
            }
            return this;
        }

        List<Card> build() {
            return cards;
        }
    }
}
