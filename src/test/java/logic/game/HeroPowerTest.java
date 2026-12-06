package logic.game;

import logic.card.CardLibrary;
import logic.character.ArmorUpPower;
import logic.character.CallRatPower;
import logic.character.FireSparkPower;
import logic.character.HeroPower;
import logic.character.Minion;
import logic.character.ShadowShotPower;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeroPowerTest {

    private Player first;
    private Player second;
    private GameManager game;

    @BeforeEach
    void setUp() throws InvalidActionException {
        first = TestHelper.playerWithDeck("P1", 30);
        second = TestHelper.playerWithDeck("P2", 30);
        game = TestHelper.startedGame(first, second);
        TestHelper.giveMana(first, 10);
    }

    private Minion placeMinion(Player owner) {
        Minion minion = CardLibrary.ironSquire().createMinion(owner); // 2/3
        owner.getBoard().add(minion);
        return minion;
    }

    // ---------------- Iron Knight ----------------

    @Test
    void armorUpGivesTwoArmor() throws InvalidActionException {
        first.getHero().setHeroPower(new ArmorUpPower());
        int manaBefore = first.getMana().getAvailable();

        game.useHeroPower(null);

        assertEquals(2, first.getHero().getArmor());
        assertEquals(manaBefore - 2, first.getMana().getAvailable());
    }

    // ---------------- Flame Mage ----------------

    @Test
    void fireSparkDealsOneDamageToChosenMinion() throws InvalidActionException {
        first.getHero().setHeroPower(new FireSparkPower());
        Minion enemy = placeMinion(second);

        game.useHeroPower(enemy);

        assertEquals(enemy.getMaxHealth() - 1, enemy.getHealth());
    }

    @Test
    void fireSparkCanTargetAnyHero() throws InvalidActionException {
        first.getHero().setHeroPower(new FireSparkPower());

        game.useHeroPower(second.getHero());

        assertEquals(second.getHero().getMaxHealth() - 1, second.getHero().getHealth());
        assertEquals(first.getHero().getMaxHealth(), first.getHero().getHealth());
    }

    @Test
    void fireSparkNeedsATargetAndCostsNothingWithout() {
        first.getHero().setHeroPower(new FireSparkPower());
        int manaBefore = first.getMana().getAvailable();

        assertTrue(first.getHero().getHeroPower().requiresTarget());
        assertThrows(InvalidActionException.class, () -> game.useHeroPower(null));

        assertEquals(manaBefore, first.getMana().getAvailable());
        assertFalse(first.getHero().getHeroPower().isUsedThisTurn());
    }

    // ---------------- Squealer ----------------

    @Test
    void callRatSummonsOneOneRat() throws InvalidActionException {
        first.getHero().setHeroPower(new CallRatPower());

        game.useHeroPower(null);

        assertEquals(1, first.getBoard().size());
        Minion rat = first.getBoard().getMinions().get(0);
        assertEquals("Rat", rat.getName());
        assertEquals(1, rat.getAttack());
        assertEquals(1, rat.getHealth());
    }

    @Test
    void callRatIsRefusedWhenBoardIsFullAndCostsNothing() {
        first.getHero().setHeroPower(new CallRatPower());
        for (int i = 0; i < Board.MAX_SIZE; i++) {
            placeMinion(first);
        }
        int manaBefore = first.getMana().getAvailable();

        assertThrows(InvalidActionException.class, () -> game.useHeroPower(null));

        assertEquals(manaBefore, first.getMana().getAvailable());
        assertEquals(Board.MAX_SIZE, first.getBoard().size());
        assertFalse(first.getHero().getHeroPower().isUsedThisTurn());
    }

    // ---------------- Shadow Hunter ----------------

    @Test
    void shadowShotDamagesOnlyTheEnemyHero() throws InvalidActionException {
        first.getHero().setHeroPower(new ShadowShotPower());
        placeMinion(second);

        game.useHeroPower(null);

        assertEquals(second.getHero().getMaxHealth() - 2, second.getHero().getHealth());
        assertEquals(first.getHero().getMaxHealth(), first.getHero().getHealth());
        assertEquals(3, second.getBoard().getMinions().get(0).getHealth());
    }

    @Test
    void shadowShotIsAbsorbedByEnemyArmorFirst() throws InvalidActionException {
        first.getHero().setHeroPower(new ShadowShotPower());
        second.getHero().gainArmor(1);

        game.useHeroPower(null);

        assertEquals(0, second.getHero().getArmor());
        assertEquals(second.getHero().getMaxHealth() - 1, second.getHero().getHealth());
    }

    // ---------------- Shared rules ----------------

    @Test
    void heroPowerCanBeUsedOnlyOncePerTurn() throws InvalidActionException {
        first.getHero().setHeroPower(new ArmorUpPower());
        game.useHeroPower(null);

        assertThrows(InvalidActionException.class, () -> game.useHeroPower(null));
        assertEquals(2, first.getHero().getArmor());
    }

    @Test
    void rosterGivesEachHeroItsOwnPower() {
        assertInstanceOf(ArmorUpPower.class, powerOf("Iron Knight"));
        assertInstanceOf(FireSparkPower.class, powerOf("Flame Mage"));
        assertInstanceOf(CallRatPower.class, powerOf("Squealer"));
        assertInstanceOf(ShadowShotPower.class, powerOf("Shadow Hunter"));
    }

    @Test
    void everyHeroPowerHasADescription() {
        for (HeroDefinition hero : HeroRoster.getHeroes()) {
            assertFalse(hero.previewHeroPower().getDescription().isBlank(), hero.getName());
        }
    }

    private static HeroPower powerOf(String heroName) {
        return HeroRoster.getHeroes().stream()
                .filter(hero -> hero.getName().equals(heroName))
                .findFirst().orElseThrow()
                .createHero().getHeroPower();
    }
}
