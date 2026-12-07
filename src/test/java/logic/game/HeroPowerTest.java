package logic.game;

import logic.card.CardLibrary;
import logic.card.MinionCard;
import logic.character.BloodBulwarkPower;
import logic.character.BloodFlamePower;
import logic.character.DarkPactPower;
import logic.character.HeroPower;
import logic.character.Minion;
import logic.character.RatOfferingPower;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for the Blood Offering hero powers of the four heroes. */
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

    private Minion place(Player owner, MinionCard card) {
        Minion minion = card.createMinion(owner);
        owner.getBoard().add(minion);
        return minion;
    }

    private Minion placeSquire(Player owner) {
        return place(owner, CardLibrary.ironSquire()); // 2/3
    }

    // ---------------- Shared rules ----------------

    @Test
    void offeringIsSacrificedAndManaIsSpent() throws InvalidActionException {
        first.getHero().setHeroPower(new BloodBulwarkPower());
        Minion squire = placeSquire(first);
        int manaBefore = first.getMana().getAvailable();

        game.useHeroPower(squire, null);

        assertFalse(first.getBoard().contains(squire));
        assertEquals(manaBefore - 1, first.getMana().getAvailable());
        assertTrue(first.getHero().getHeroPower().isUsedThisTurn());
    }

    @Test
    void powerNeedsAFriendlyMinionAndCostsNothingWithout() {
        first.getHero().setHeroPower(new BloodBulwarkPower());
        Minion enemy = placeSquire(second);
        int manaBefore = first.getMana().getAvailable();

        assertThrows(InvalidActionException.class, () -> game.useHeroPower(null, null));
        assertThrows(InvalidActionException.class, () -> game.useHeroPower(enemy, null));

        assertTrue(second.getBoard().contains(enemy));
        assertEquals(manaBefore, first.getMana().getAvailable());
        assertFalse(first.getHero().getHeroPower().isUsedThisTurn());
    }

    @Test
    void heroPowerCanBeUsedOnlyOncePerTurn() throws InvalidActionException {
        first.getHero().setHeroPower(new BloodBulwarkPower());
        Minion a = placeSquire(first);
        Minion b = placeSquire(first);

        game.useHeroPower(a, null);

        assertThrows(InvalidActionException.class, () -> game.useHeroPower(b, null));
        assertTrue(first.getBoard().contains(b));
        assertEquals(3, first.getHero().getArmor());
    }

    @Test
    void offeringTriggersItsDeathrattle() throws InvalidActionException {
        first.getHero().setHeroPower(new BloodBulwarkPower());
        Minion colossus = place(first, CardLibrary.bloodColossus()); // Deathrattle: 2 Hound Pups

        game.useHeroPower(colossus, null);

        List<String> names = first.getBoard().getMinions().stream().map(Minion::getName).toList();
        assertEquals(List.of("Hound Pup", "Hound Pup"), names);
    }

    // ---------------- Iron Knight ----------------

    @Test
    void bloodBulwarkGivesArmorEqualToCurrentHealth() throws InvalidActionException {
        first.getHero().setHeroPower(new BloodBulwarkPower());
        Minion squire = placeSquire(first);
        squire.takeDamage(1); // 2/2 now

        game.useHeroPower(squire, null);

        assertEquals(2, first.getHero().getArmor());
    }

    // ---------------- Flame Mage ----------------

    @Test
    void bloodFlameDealsDamageEqualToAttack() throws InvalidActionException {
        first.getHero().setHeroPower(new BloodFlamePower());
        Minion squire = placeSquire(first); // attack 2

        game.useHeroPower(squire, second.getHero());

        assertEquals(second.getHero().getMaxHealth() - 2, second.getHero().getHealth());
    }

    @Test
    void bloodFlameNeedsATargetOtherThanTheOffering() {
        first.getHero().setHeroPower(new BloodFlamePower());
        Minion squire = placeSquire(first);
        int manaBefore = first.getMana().getAvailable();

        assertTrue(first.getHero().getHeroPower().requiresTarget());
        assertThrows(InvalidActionException.class, () -> game.useHeroPower(squire, null));
        assertThrows(InvalidActionException.class, () -> game.useHeroPower(squire, squire));

        assertTrue(first.getBoard().contains(squire));
        assertEquals(manaBefore, first.getMana().getAvailable());
    }

    // ---------------- Squealer ----------------

    @Test
    void ratOfferingSummonsRatAndDrawsCard() throws InvalidActionException {
        first.getHero().setHeroPower(new RatOfferingPower());
        Minion squire = placeSquire(first);
        int handBefore = first.getHand().size();

        game.useHeroPower(squire, null);

        assertEquals(1, first.getBoard().size());
        assertEquals("Rat", first.getBoard().getMinions().get(0).getName());
        assertEquals(handBefore + 1, first.getHand().size());
    }

    @Test
    void ratOfferingWorksOnFullBoardBecauseTheOfferingFreesASlot() throws InvalidActionException {
        first.getHero().setHeroPower(new RatOfferingPower());
        Minion offering = placeSquire(first);
        for (int i = 1; i < Board.MAX_SIZE; i++) {
            placeSquire(first);
        }

        game.useHeroPower(offering, null);

        assertEquals(Board.MAX_SIZE, first.getBoard().size());
        assertEquals("Rat", first.getBoard().getMinions().get(Board.MAX_SIZE - 1).getName());
    }

    // ---------------- Shadow Hunter ----------------

    @Test
    void darkPactIsFreeAndGivesOneManaThisTurn() throws InvalidActionException {
        first.getHero().setHeroPower(new DarkPactPower());
        Minion squire = placeSquire(first);
        int manaBefore = first.getMana().getAvailable();

        game.useHeroPower(squire, null);

        assertEquals(manaBefore + 1, first.getMana().getAvailable());
    }

    // ---------------- Roster ----------------

    @Test
    void rosterGivesEachHeroItsOwnPower() {
        assertInstanceOf(BloodBulwarkPower.class, powerOf("Iron Knight"));
        assertInstanceOf(BloodFlamePower.class, powerOf("Flame Mage"));
        assertInstanceOf(RatOfferingPower.class, powerOf("Squealer"));
        assertInstanceOf(DarkPactPower.class, powerOf("Shadow Hunter"));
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
