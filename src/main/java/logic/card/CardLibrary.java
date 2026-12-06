package logic.card;

import logic.effect.DamageEnemyHeroEffect;
import logic.effect.DealDamageEffect;
import logic.effect.DrawCardsEffect;
import logic.effect.GainArmorEffect;
import logic.effect.GainTemporaryManaEffect;
import logic.effect.HealEffect;
import logic.effect.SummonMinionEffect;

import java.util.EnumSet;
import java.util.List;

/**
 * All card definitions used in the game. Each method returns a new card,
 * so every card in a deck is a separate object.
 * The cards here are a starter set and can be replaced later.
 */
public final class CardLibrary {

    private CardLibrary() {
        // Utility class, not meant to be instantiated.
    }

    // ---------------- Special ----------------

    public static SpellCard theCoin() {
        return new SpellCard("The Coin", 0, Rarity.COMMON,
                "Gain 1 mana this turn only.", new GainTemporaryManaEffect(1));
    }

    /** Token summoned by Grave Hound and Blood Colossus. Not part of any deck. */
    public static MinionCard houndPup() {
        return new MinionCard("Hound Pup", 1, Rarity.COMMON, 1, 1);
    }

    /** Token summoned by Squealer's hero power. Not part of any deck. */
    public static MinionCard rat() {
        return new MinionCard("Rat", 1, Rarity.COMMON, 1, 1);
    }

    // ---------------- Minions ----------------

    public static MinionCard emberImp() {
        return new MinionCard("Ember Imp", 1, Rarity.COMMON,
                "Battlecry: Deal 1 damage.",
                1, 1, 0, null, new DealDamageEffect(1), null, null);
    }

    public static MinionCard riverScout() {
        return new MinionCard("River Scout", 1, Rarity.COMMON, 2, 1);
    }

    public static MinionCard boneRat() {
        return new MinionCard("Bone Rat", 1, Rarity.COMMON,
                "Deathrattle: Deal 1 damage to the enemy hero.",
                1, 1, 0, null, null, new DamageEnemyHeroEffect(1), null);
    }

    public static MinionCard ironSquire() {
        return new MinionCard("Iron Squire", 2, Rarity.COMMON, 2, 3);
    }

    public static MinionCard swiftRaider() {
        return new MinionCard("Swift Raider", 2, Rarity.COMMON, "Charge",
                2, 1, 0, EnumSet.of(Keyword.CHARGE), null, null, null);
    }

    public static MinionCard graveHound() {
        return new MinionCard("Grave Hound", 2, Rarity.RARE,
                "Deathrattle: Summon a 1/1 Hound Pup.",
                2, 2, 0, null, null, new SummonMinionEffect(houndPup()), null);
    }

    public static MinionCard stoneGuardian() {
        return new MinionCard("Stone Guardian", 3, Rarity.COMMON,
                "Battlecry: Gain 3 armor.",
                3, 3, 0, null, new GainArmorEffect(3), null, null);
    }

    public static MinionCard bloodWraith() {
        return new MinionCard("Blood Wraith", 2, Rarity.RARE,
                "Blood cost 1: sacrifice 1 of your minions to play this.",
                5, 5, 1, null, null, null, null);
    }

    public static MinionCard bloodColossus() {
        return new MinionCard("Blood Colossus", 4, Rarity.EPIC,
                "Sacrifice 2 minions.\n"
                        + "Deathrattle: Summon two 1/1 Hound Pups.",
                7, 7, 2, null, null, new SummonMinionEffect(houndPup(), 2), null);
    }

    public static MinionCard ancientBloodKing() {
        return new MinionCard("Ancient Blood King", 6, Rarity.LEGENDARY,
                "Sacrifice 3 minions.\n"
                        + "Battlecry: Deal 3 damage.",
                9, 9, 3, null, new DealDamageEffect(3), null, null);
    }

    public static MinionCard stormLord() {
        return new MinionCard("Storm Lord", 7, Rarity.LEGENDARY, "Charge",
                6, 6, 0, EnumSet.of(Keyword.CHARGE), null, null, null);
    }

    // ---------------- Spells ----------------

    public static SpellCard fireBolt() {
        return new SpellCard("Fire Bolt", 2, Rarity.COMMON,
                "Deal 3 damage.", new DealDamageEffect(3));
    }

    public static SpellCard healingLight() {
        return new SpellCard("Healing Light", 1, Rarity.COMMON,
                "Restore 4 health.", new HealEffect(4));
    }

    public static SpellCard arcaneInsight() {
        return new SpellCard("Arcane Insight", 3, Rarity.COMMON,
                "Draw 2 cards.", new DrawCardsEffect(2));
    }

    public static SpellCard stoneSkin() {
        return new SpellCard("Stone Skin", 1, Rarity.COMMON,
                "Gain 5 armor.", new GainArmorEffect(5));
    }

    // ---------------- Weapons ----------------

    public static WeaponCard rustyBlade() {
        return new WeaponCard("Rusty Blade", 2, Rarity.COMMON,
                "A 2/2 weapon.", 2, 2);
    }

    /** @return one copy of every card that can go into a deck */
    public static List<Card> collectibleCards() {
        return List.of(emberImp(), riverScout(), boneRat(), ironSquire(), swiftRaider(),
                graveHound(), stoneGuardian(), bloodWraith(), bloodColossus(),
                ancientBloodKing(), stormLord(), fireBolt(), healingLight(),
                arcaneInsight(), stoneSkin(), rustyBlade());
    }
}
