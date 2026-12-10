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

    /**
     * Rat King: fill the board with Rats and Deathrattle bodies, grow Grave Feaster
     * from deaths, then trade the board for blood-cost giants.
     * 6 blood-cost minions need 11 sacrifices; the cheap cards alone make 16 bodies
     * (plus Rat King's Rats and the Rat left by Rat Offering), so fodder rarely runs out.
     * Stone Guardians give some armor, because the deck has no healing. Average cost 2.55.
     */
    public static List<Card> squealerRatKing() {
        return new CardList()
                // Fodder
                .add(CardLibrary::plagueRat, 2)
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::ratNest, 1)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::stoneGuardian, 2)
                // Payoff and card draw
                .add(CardLibrary::graveFeaster, 2)
                .add(CardLibrary::bloodRitual, 1)
                // Blood-cost giants
                .add(CardLibrary::bloodWraith, 2)
                .add(CardLibrary::bloodColossus, 2)
                .add(CardLibrary::ratKing, 1)
                .add(CardLibrary::ancientBloodKing, 1)
                .build();
    }

    // ---------------- Iron Knight ----------------

    /**
     * Fortress: Taunt walls, healing and armor stop early attacks; Shield Slam turns
     * stored armor into removal; Iron Colossus anchors the late game.
     * Only 1 draw card, because running out of cards loses the game. Average cost 2.3.
     */
    public static List<Card> knightFortress() {
        return new CardList()
                // Minions
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::bulwarkSentinel, 2)
                .add(CardLibrary::stoneGuardian, 2)
                .add(CardLibrary::ironColossus, 1)
                // Spells
                .add(CardLibrary::stoneSkin, 1)
                .add(CardLibrary::healingLight, 2)
                .add(CardLibrary::shieldSlam, 2)
                .add(CardLibrary::fireBolt, 2)
                .add(CardLibrary::arcaneInsight, 1)
                // Weapon
                .add(CardLibrary::towerShield, 1)
                .build();
    }

    /**
     * Iron Knight "Iron Charge": Charge minions and weapons for steady pressure.
     * 14 minions + 4 spells + 2 weapons.
     */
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

    /**
     * Spell combo: survive with cheap spells and armor, gather spells with
     * Cinder Scholar and Kindle, then cast several spells in one turn and
     * finish with Combustion. 9 minions + 11 spells, average cost 2.25.
     */
    public static List<Card> mageCombustion() {
        return new CardList()
                // Minions
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::sparkAdept, 2)
                .add(CardLibrary::cinderScholar, 2)
                .add(CardLibrary::stoneGuardian, 2)
                .add(CardLibrary::archmageOfEmbers, 1)
                // Spells
                .add(CardLibrary::kindle, 2)
                .add(CardLibrary::stoneSkin, 2)
                .add(CardLibrary::fireBolt, 2)
                .add(CardLibrary::flameWave, 2)
                .add(CardLibrary::arcaneInsight, 1)
                .add(CardLibrary::combustion, 2)
                .build();
    }

    /**
     * Flame Mage "Arcane Control": draw cards and heal to survive, then finish with
     * blood-cost giants. 12 minions + 8 spells.
     */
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

    /**
     * Shadow Rush: cheap Charge minions and weapons hit the enemy hero from turn 1,
     * Dark Pact turns minions that already attacked into extra mana, Piercing Shot clears Taunt blockers.
     * Average cost 2.1 and no card draw: strong early, runs out of cards late.
     */
    public static List<Card> hunterShadowRush() {
        return new CardList()
                // Minions
                .add(CardLibrary::emberImp, 2)
                .add(CardLibrary::ironSquire, 2)
                .add(CardLibrary::boneRat, 2)
                .add(CardLibrary::swiftRaider, 2)
                .add(CardLibrary::packWolf, 2)
                .add(CardLibrary::graveHound, 2)
                .add(CardLibrary::shadowblade, 1)
                // Spells
                .add(CardLibrary::piercingShot, 2)
                .add(CardLibrary::fireBolt, 2)
                // Weapons
                .add(CardLibrary::huntingBow, 2)
                .add(CardLibrary::rustyBlade, 1)
                .build();
    }

    /**
     * Shadow Hunter "Beast Pack": minions with Deathrattle that keep the board full.
     * 16 minions + 4 spells.
     */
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
