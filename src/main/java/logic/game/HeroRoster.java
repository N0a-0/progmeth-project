package logic.game;

import logic.character.ArmorUpPower;
import logic.character.CallRatPower;
import logic.character.FireSparkPower;
import logic.character.ShadowShotPower;

import java.util.List;

/**
 * All heroes that can be chosen, each with 2 pre-made decks.
 * Each hero has its own hero power (a subclass of HeroPower);
 * to change one, replace the power's constructor reference below.
 */
public final class HeroRoster {

    private static final List<HeroDefinition> HEROES = List.of(
            new HeroDefinition("Iron Knight",
                    "A sturdy defender who outlasts the enemy.",
                    "/images/heroes/iron_knight.jpg",
                    ArmorUpPower::new,
                    List.of(
                            new DeckDefinition("Fortress",
                                    "Taunt walls and armor. Shield Slam turns armor into removal.",
                                    DeckFactory::knightFortress),
                            new DeckDefinition("Iron Charge",
                                    "Weapons and Charge minions for steady pressure.",
                                    DeckFactory::knightIronCharge))),

            new HeroDefinition("Flame Mage",
                    "A spellcaster who burns the board.",
                    "/images/heroes/flame_mage.jpg",
                    FireSparkPower::new,
                    List.of(
                            new DeckDefinition("Combustion",
                                    "Spell combo: chain cheap spells in one turn, then finish with Combustion.",
                                    DeckFactory::mageCombustion),
                            new DeckDefinition("Arcane Control",
                                    "Draw cards, survive, then finish with giants.",
                                    DeckFactory::mageArcaneControl))),

            new HeroDefinition("Squealer",
                    "Floods the board with minions, then sacrifices them for monsters.",
                    "/images/heroes/squealer.png",
                    CallRatPower::new,
                    List.of(
                            new DeckDefinition("Blood Feast",
                                    "Almost all minions. Fill the board, then trade it for blood-cost giants.",
                                    DeckFactory::squealerBloodFeast),
                            new DeckDefinition("Rat King",
                                    "Flood the board with Rats, feed Grave Feaster, then sacrifice for giants.",
                                    DeckFactory::squealerRatKing))),

            new HeroDefinition("Shadow Hunter",
                    "A fast attacker who hits the enemy hero early.",
                    "/images/heroes/shadow_hunter.jpg",
                    ShadowShotPower::new,
                    List.of(
                            new DeckDefinition("Shadow Rush",
                                    "Charge minions, weapons and Shadow Shot. Win before turn 7.",
                                    DeckFactory::hunterShadowRush),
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
