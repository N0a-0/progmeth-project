package logic.card;

import logic.effect.AddCardToHandEffect;
import logic.effect.CompositeEffect;
import logic.effect.DamageAllEnemyMinionsEffect;
import logic.effect.DamageEnemyHeroEffect;
import logic.effect.DamageMinionEffect;
import logic.effect.DamagePerSpellEffect;
import logic.effect.DestroyFriendlyMinionEffect;
import logic.effect.DealDamageEffect;
import logic.effect.DrawCardsEffect;
import logic.effect.DrawSpellEffect;
import logic.effect.GainAttackEffect;
import logic.effect.GainArmorEffect;
import logic.effect.GainTemporaryManaEffect;
import logic.effect.HealEffect;
import logic.effect.RefreshHeroPowerEffect;
import logic.effect.SpendArmorDamageEffect;
import logic.effect.SummonMinionEffect;

import logic.game.Board;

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

    /**
     * @return The Coin: 0-mana spell, gain 1 mana this turn only.
     * Given to the second player after the mulligan.
     */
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

    /** Token added to the hand by Archmage of Embers. Not part of any deck. */
    public static SpellCard cinder() {
        return new SpellCard("Cinder", 1, Rarity.COMMON,
                "Deal 1 damage.", new DealDamageEffect(1));
    }

    // ---------------- Minions ----------------

    /** @return Ember Imp: 1-mana 1/1 minion. Battlecry: deal 1 damage to a chosen target. */
    public static MinionCard emberImp() {
        return new MinionCard("Ember Imp", 1, Rarity.COMMON,
                "Battlecry: Deal 1 damage.",
                1, 1, 0, null, new DealDamageEffect(1), null, null);
    }

    /** @return River Scout: 1-mana 2/1 minion with no ability. */
    public static MinionCard riverScout() {
        return new MinionCard("River Scout", 1, Rarity.COMMON, 2, 1);
    }

    /** @return Bone Rat: 1-mana 1/1 minion. Deathrattle: deal 1 damage to the enemy hero. */
    public static MinionCard boneRat() {
        return new MinionCard("Bone Rat", 1, Rarity.COMMON,
                "Deathrattle: Deal 1 damage to the enemy hero.",
                1, 1, 0, null, null, new DamageEnemyHeroEffect(1), null);
    }

    /** @return Iron Squire: 2-mana 2/3 minion with no ability. */
    public static MinionCard ironSquire() {
        return new MinionCard("Iron Squire", 2, Rarity.COMMON, 2, 3);
    }

    /** @return Swift Raider: 2-mana 2/1 minion with Charge. */
    public static MinionCard swiftRaider() {
        return new MinionCard("Swift Raider", 2, Rarity.COMMON, "Charge",
                2, 1, 0, EnumSet.of(Keyword.CHARGE), null, null, null);
    }

    /** @return Grave Hound: 2-mana 2/2 minion. Deathrattle: summon a 1/1 Hound Pup. */
    public static MinionCard graveHound() {
        return new MinionCard("Grave Hound", 2, Rarity.RARE,
                "Deathrattle: Summon a 1/1 Hound Pup.",
                2, 2, 0, null, null, new SummonMinionEffect(houndPup()), null);
    }

    /** @return Stone Guardian: 3-mana 3/3 minion. Battlecry: your hero gains 3 armor. */
    public static MinionCard stoneGuardian() {
        return new MinionCard("Stone Guardian", 3, Rarity.COMMON,
                "Battlecry: Gain 3 armor.",
                3, 3, 0, null, new GainArmorEffect(3), null, null);
    }

    /** @return Blood Wraith: 2-mana 5/5 minion with blood cost 1 (sacrifice 1 of your minions). */
    public static MinionCard bloodWraith() {
        return new MinionCard("Blood Wraith", 2, Rarity.RARE,
                "Blood cost 1: sacrifice 1 of your minions to play this.",
                5, 5, 1, null, null, null, null);
    }

    /**
     * @return Blood Colossus: 4-mana 7/7 minion with blood cost 2.
     * Deathrattle: summon two 1/1 Hound Pups.
     */
    public static MinionCard bloodColossus() {
        return new MinionCard("Blood Colossus", 4, Rarity.EPIC,
                "Sacrifice 2 minions.\n"
                        + "Deathrattle: Summon two 1/1 Hound Pups.",
                7, 7, 2, null, null, new SummonMinionEffect(houndPup(), 2), null);
    }

    /**
     * @return Ancient Blood King: 6-mana 9/9 legendary minion with blood cost 3.
     * Battlecry: deal 3 damage to a chosen target.
     */
    public static MinionCard ancientBloodKing() {
        return new MinionCard("Ancient Blood King", 6, Rarity.LEGENDARY,
                "Sacrifice 3 minions.\n"
                        + "Battlecry: Deal 3 damage.",
                9, 9, 3, null, new DealDamageEffect(3), null, null);
    }

    /** @return Storm Lord: 7-mana 6/6 legendary minion with Charge. */
    public static MinionCard stormLord() {
        return new MinionCard("Storm Lord", 7, Rarity.LEGENDARY, "Charge",
                6, 6, 0, EnumSet.of(Keyword.CHARGE), null, null, null);
    }

    // ---------------- Flame Mage: spell combo ----------------

    /** @return Spark Adept: 1-mana 1/2 minion. After you cast a spell, it gains +1 Attack. */
    public static MinionCard sparkAdept() {
        return new MinionCard("Spark Adept", 1, Rarity.COMMON,
                "After you cast a spell, gain +1 Attack.",
                1, 2, 0, null, null, null, null,
                new Trigger(TriggerType.AFTER_FRIENDLY_SPELL, new GainAttackEffect(1)));
    }

    /** @return Cinder Scholar: 2-mana 2/2 minion. Battlecry: draw a spell from your deck. */
    public static MinionCard cinderScholar() {
        return new MinionCard("Cinder Scholar", 2, Rarity.RARE,
                "Battlecry: Draw a spell from your deck.",
                2, 2, 0, null, new DrawSpellEffect(), null, null);
    }

    /**
     * @return Archmage of Embers: 6-mana 4/5 legendary minion.
     * After you cast a spell, add a {@link #cinder() Cinder} to your hand.
     */
    public static MinionCard archmageOfEmbers() {
        return new MinionCard("Archmage of Embers", 6, Rarity.LEGENDARY,
                "After you cast a spell, add a Cinder (1 dmg) to your hand.",
                4, 5, 0, null, null, null, null,
                new Trigger(TriggerType.AFTER_FRIENDLY_SPELL, new AddCardToHandEffect(CardLibrary::cinder)));
    }

    /** @return Kindle: 1-mana spell, deal 1 damage to a chosen target, then draw a card. */
    public static SpellCard kindle() {
        return new SpellCard("Kindle", 1, Rarity.COMMON,
                "Deal 1 damage. Draw a card.",
                new CompositeEffect(new DealDamageEffect(1), new DrawCardsEffect(1)));
    }

    /** @return Flame Wave: 2-mana spell, deal 1 damage to every enemy minion. */
    public static SpellCard flameWave() {
        return new SpellCard("Flame Wave", 2, Rarity.COMMON,
                "Deal 1 damage to all enemy minions.", new DamageAllEnemyMinionsEffect(1));
    }

    /**
     * @return Combustion: 5-mana spell, deal 2 damage to the enemy hero for each other spell
     * cast this turn (at most 8).
     */
    public static SpellCard combustion() {
        return new SpellCard("Combustion", 5, Rarity.EPIC,
                "Deal 2 to the enemy hero per other spell cast this turn. Max 8.",
                new DamagePerSpellEffect(2, 8));
    }

    // ---------------- Shadow Hunter: aggro ----------------

    /**
     * @return Pack Wolf: 3-mana 2/2 minion with Charge.
     * Deathrattle: deal 1 damage to the enemy hero.
     */
    public static MinionCard packWolf() {
        return new MinionCard("Pack Wolf", 3, Rarity.COMMON,
                "Charge. Deathrattle: Deal 1 damage to the enemy hero.",
                2, 2, 0, EnumSet.of(Keyword.CHARGE), null, new DamageEnemyHeroEffect(1), null);
    }

    /**
     * @return Shadowblade: 4-mana 4/2 legendary minion with Charge.
     * Battlecry: your hero power can be used again this turn.
     */
    public static MinionCard shadowblade() {
        return new MinionCard("Shadowblade", 4, Rarity.LEGENDARY,
                "Charge. Battlecry: Your hero power can be used again this turn.",
                4, 2, 0, EnumSet.of(Keyword.CHARGE), new RefreshHeroPowerEffect(), null, null);
    }

    /** @return Piercing Shot: 2-mana spell, deal 2 damage to a chosen minion (4 if it has Taunt). */
    public static SpellCard piercingShot() {
        return new SpellCard("Piercing Shot", 2, Rarity.COMMON,
                "Deal 2 damage to a minion. Deal 4 instead if it has Taunt.",
                new DamageMinionEffect(2, 4));
    }

    /** @return Hunting Bow: 3-mana 2/2 weapon. After your hero attacks, deal 1 damage to the enemy hero. */
    public static WeaponCard huntingBow() {
        return new WeaponCard("Hunting Bow", 3, Rarity.RARE,
                "After your hero attacks, deal 1 damage to the enemy hero.",
                2, 2, new DamageEnemyHeroEffect(1));
    }

    // ---------------- Squealer: swarm and sacrifice ----------------

    /** @return Plague Rat: 1-mana 1/1 minion. Deathrattle: summon a 1/1 Rat. */
    public static MinionCard plagueRat() {
        return new MinionCard("Plague Rat", 1, Rarity.COMMON,
                "Deathrattle: Summon a 1/1 Rat.",
                1, 1, 0, null, null, new SummonMinionEffect(rat()), null);
    }

    /** @return Grave Feaster: 3-mana 3/3 minion. Whenever another friendly minion dies, it gains +1 Attack. */
    public static MinionCard graveFeaster() {
        return new MinionCard("Grave Feaster", 3, Rarity.RARE,
                "Whenever another friendly minion dies, gain +1 Attack.",
                3, 3, 0, null, null, null, null,
                new Trigger(TriggerType.FRIENDLY_MINION_DIES, new GainAttackEffect(1)));
    }

    /**
     * @return Rat King: 5-mana 4/4 legendary minion with blood cost 2.
     * Battlecry: fill your board with 1/1 Rats.
     */
    public static MinionCard ratKing() {
        return new MinionCard("Rat King", 5, Rarity.LEGENDARY,
                "Sacrifice 2 minions.\n"
                        + "Battlecry: Fill your board with 1/1 Rats.",
                4, 4, 2, null, new SummonMinionEffect(rat(), Board.MAX_SIZE), null, null);
    }

    /** @return Rat Nest: 2-mana spell, summon two 1/1 Rats. */
    public static SpellCard ratNest() {
        return new SpellCard("Rat Nest", 2, Rarity.COMMON,
                "Summon two 1/1 Rats.", new SummonMinionEffect(rat(), 2));
    }

    /** @return Blood Ritual: 2-mana spell, destroy one of your minions, then draw 2 cards. */
    public static SpellCard bloodRitual() {
        return new SpellCard("Blood Ritual", 2, Rarity.RARE,
                "Destroy one of your minions. Draw 2 cards.",
                new CompositeEffect(new DestroyFriendlyMinionEffect(), new DrawCardsEffect(2)));
    }

    // ---------------- Iron Knight: control ----------------

    /** @return Bulwark Sentinel: 3-mana 1/5 minion with Taunt. */
    public static MinionCard bulwarkSentinel() {
        return new MinionCard("Bulwark Sentinel", 3, Rarity.COMMON, "Taunt",
                1, 5, 0, EnumSet.of(Keyword.TAUNT), null, null, null);
    }

    /** @return Iron Colossus: 7-mana 6/7 legendary minion with Taunt. Battlecry: your hero gains 4 armor. */
    public static MinionCard ironColossus() {
        return new MinionCard("Iron Colossus", 7, Rarity.LEGENDARY,
                "Taunt. Battlecry: Gain 4 armor.",
                6, 7, 0, EnumSet.of(Keyword.TAUNT), new GainArmorEffect(4), null, null);
    }

    /** @return Shield Slam: 2-mana spell, remove all your armor and deal that much damage to a chosen minion. */
    public static SpellCard shieldSlam() {
        return new SpellCard("Shield Slam", 2, Rarity.RARE,
                "Spend all your armor. Deal that much damage to a minion.",
                new SpendArmorDamageEffect());
    }

    /** @return Tower Shield: 3-mana 1/2 weapon. After your hero attacks, your hero gains 2 armor. */
    public static WeaponCard towerShield() {
        return new WeaponCard("Tower Shield", 3, Rarity.COMMON,
                "After your hero attacks, gain 2 armor.",
                1, 2, new GainArmorEffect(2));
    }

    // ---------------- Spells ----------------

    /** @return Fire Bolt: 2-mana spell, deal 3 damage to a chosen target. */
    public static SpellCard fireBolt() {
        return new SpellCard("Fire Bolt", 2, Rarity.COMMON,
                "Deal 3 damage.", new DealDamageEffect(3));
    }

    /** @return Healing Light: 1-mana spell, restore 4 health to a chosen target. */
    public static SpellCard healingLight() {
        return new SpellCard("Healing Light", 1, Rarity.COMMON,
                "Restore 4 health.", new HealEffect(4));
    }

    /** @return Arcane Insight: 3-mana spell, draw 2 cards. */
    public static SpellCard arcaneInsight() {
        return new SpellCard("Arcane Insight", 3, Rarity.COMMON,
                "Draw 2 cards.", new DrawCardsEffect(2));
    }

    /** @return Stone Skin: 1-mana spell, your hero gains 3 armor. */
    public static SpellCard stoneSkin() {
        return new SpellCard("Stone Skin", 1, Rarity.COMMON,
                "Gain 3 armor.", new GainArmorEffect(3));
    }

    // ---------------- Weapons ----------------

    /** @return Rusty Blade: 2-mana 2/2 weapon with no special effect. */
    public static WeaponCard rustyBlade() {
        return new WeaponCard("Rusty Blade", 2, Rarity.COMMON,
                "A 2/2 weapon.", 2, 2);
    }

    /** @return one copy of every card that can go into a deck */
    public static List<Card> collectibleCards() {
        return List.of(emberImp(), riverScout(), boneRat(), ironSquire(), swiftRaider(),
                graveHound(), stoneGuardian(), bloodWraith(), bloodColossus(),
                ancientBloodKing(), stormLord(), fireBolt(), healingLight(),
                arcaneInsight(), stoneSkin(), rustyBlade(),
                sparkAdept(), cinderScholar(), archmageOfEmbers(),
                kindle(), flameWave(), combustion(),
                packWolf(), shadowblade(), piercingShot(), huntingBow(),
                plagueRat(), graveFeaster(), ratKing(), ratNest(), bloodRitual(),
                bulwarkSentinel(), ironColossus(), shieldSlam(), towerShield());
    }
}
