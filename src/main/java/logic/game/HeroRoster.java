package logic.game;

import logic.character.ArmorUpPower;

import java.util.List;

/**
 * All heroes that can be chosen, each with 2 pre-made decks.
 * Hero powers are placeholders (Armor Up) until the real ones are designed;
 * to change one, replace ArmorUpPower::new with the new power's constructor.
 */
public final class HeroRoster {

    private static final List<HeroDefinition> HEROES = List.of(
            new HeroDefinition("Iron Knight",
                    "A sturdy defender who outlasts the enemy.",
                    "/images/heroes/iron_knight.jpg",
                    ArmorUpPower::new, // TODO: real hero power
                    List.of(
                            new DeckDefinition("Shield Wall",
                                    "Big-health minions, armor and healing.",
                                    DeckFactory::knightShieldWall),
                            new DeckDefinition("Iron Charge",
                                    "Weapons and Charge minions for steady pressure.",
                                    DeckFactory::knightIronCharge))),

            new HeroDefinition("Flame Mage",
                    "A spellcaster who burns the board.",
                    "/images/heroes/flame_mage.jpg",
                    ArmorUpPower::new, // TODO: real hero power
                    List.of(
                            new DeckDefinition("Fire Storm",
                                    "Damage spells backed by cheap minions.",
                                    DeckFactory::mageFireStorm),
                            new DeckDefinition("Arcane Control",
                                    "Draw cards, survive, then finish with giants.",
                                    DeckFactory::mageArcaneControl))),

            new HeroDefinition("Squealer",
                    "Floods the board with minions, then sacrifices them for monsters.",
                    "/images/heroes/squealer.png",
                    ArmorUpPower::new, // TODO: real hero power
                    List.of(
                            new DeckDefinition("Blood Feast",
                                    "Almost all minions. Fill the board, then trade it for blood-cost giants.",
                                    DeckFactory::squealerBloodFeast),
                            new DeckDefinition("Sacrifice Swarm",
                                    "Cheap fodder and Deathrattles that leave bodies to sacrifice.",
                                    DeckFactory::squealerSacrificeSwarm))),

            new HeroDefinition("Shadow Hunter",
                    "A fast attacker who hits the enemy hero early.",
                    "/images/heroes/shadow_hunter.jpg",
                    ArmorUpPower::new, // TODO: real hero power
                    List.of(
                            new DeckDefinition("Rush",
                                    "Charge minions and burn to end the game fast.",
                                    DeckFactory::hunterRush),
                            new DeckDefinition("Beast Pack",
                                    "Minions with Deathrattle that keep the board full.",
                                    DeckFactory::hunterBeastPack)))
    );

    private HeroRoster() {
        // Utility class, not meant to be instantiated.
    }

    /** @return all selectable heroes, in display order */
    public static List<HeroDefinition> getHeroes() {
        return HEROES;
    }
}
