package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;
import logic.card.MinionCard;
import logic.card.PlayContext;
import logic.character.Hero;
import logic.character.Minion;
import logic.character.DarkPactPower;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for Taunt and the Shadow Hunter, Squealer and Iron Knight class cards. */
class ClassCardTest {

    private Player first;
    private Player second;
    private GameManager game;

    @BeforeEach
    void setUp() throws InvalidActionException {
        first = TestHelper.playerWithDeck("P1", 30);
        second = TestHelper.playerWithDeck("P2", 30);
        game = TestHelper.startedGame(first, second);
        TestHelper.giveMana(first, 15);
    }

    private Card addToHand(Player player, Card card) {
        player.getHand().add(card);
        return card;
    }

    private Minion placeAwakeMinion(Player owner, MinionCard card) {
        Minion minion = card.createMinion(owner);
        owner.getBoard().add(minion);
        minion.resetForNewTurn();
        return minion;
    }

    // ---------------- Taunt ----------------

    @Test
    void attacksMustTargetTauntFirst() throws InvalidActionException {
        Minion attacker = placeAwakeMinion(first, CardLibrary.ironSquire());     // 2/3
        Minion other = placeAwakeMinion(second, CardLibrary.riverScout());      // 2/1
        Minion wall = placeAwakeMinion(second, CardLibrary.bulwarkSentinel()); // 1/5 Taunt

        assertThrows(InvalidActionException.class, () -> game.attack(attacker, second.getHero()));
        assertThrows(InvalidActionException.class, () -> game.attack(attacker, other));
        assertTrue(game.isBlockedByTaunt(other));
        assertFalse(game.isBlockedByTaunt(wall));

        game.attack(attacker, wall);
        assertEquals(3, wall.getHealth());
    }

    @Test
    void heroWithWeaponIsAlsoBlockedByTaunt() throws InvalidActionException {
        placeAwakeMinion(second, CardLibrary.bulwarkSentinel());
        game.playCard(addToHand(first, CardLibrary.rustyBlade()), PlayContext.none());
        assertThrows(InvalidActionException.class,
                () -> game.attack(first.getHero(), second.getHero()));
    }

    @Test
    void spellsIgnoreTaunt() throws InvalidActionException {
        placeAwakeMinion(second, CardLibrary.bulwarkSentinel());
        game.playCard(addToHand(first, CardLibrary.fireBolt()), PlayContext.withTarget(second.getHero()));
        assertEquals(17, second.getHero().getHealth());
    }

    @Test
    void tauntStopsBlockingWhenItDies() throws InvalidActionException {
        Minion wall = placeAwakeMinion(second, CardLibrary.bulwarkSentinel());
        Minion attacker = placeAwakeMinion(first, CardLibrary.riverScout());
        wall.takeDamage(5);
        game.processDeaths();
        assertDoesNotThrow(() -> game.attack(attacker, second.getHero()));
    }

    // ---------------- Shadow Hunter ----------------

    @Test
    void packWolfCanAttackAtOnceAndHitsHeroWhenItDies() throws InvalidActionException {
        Minion enemy = placeAwakeMinion(second, CardLibrary.ironSquire()); // 2/3
        Card wolf = addToHand(first, CardLibrary.packWolf());
        game.playCard(wolf, PlayContext.none());
        Minion wolfMinion = first.getBoard().getMinions().getFirst();

        game.attack(wolfMinion, enemy); // 2/2 Charge into a 2/3
        assertFalse(first.getBoard().contains(wolfMinion));
        assertEquals(1, enemy.getHealth());
        assertEquals(19, second.getHero().getHealth()); // Pack Wolf's Deathrattle
    }

    @Test
    void piercingShotDealsMoreDamageToTaunt() throws InvalidActionException {
        Minion wall = placeAwakeMinion(second, CardLibrary.bulwarkSentinel()); // 1/5
        Minion squire = placeAwakeMinion(second, CardLibrary.ironSquire());    // 2/3
        game.playCard(addToHand(first, CardLibrary.piercingShot()), PlayContext.withTarget(wall));
        game.playCard(addToHand(first, CardLibrary.piercingShot()), PlayContext.withTarget(squire));
        assertEquals(1, wall.getHealth());
        assertEquals(1, squire.getHealth());
    }

    @Test
    void piercingShotCannotTargetAHero() {
        Card shot = addToHand(first, CardLibrary.piercingShot());
        int manaBefore = first.getMana().getAvailable();
        assertThrows(InvalidActionException.class,
                () -> game.playCard(shot, PlayContext.withTarget(second.getHero())));
        assertEquals(manaBefore, first.getMana().getAvailable());
        assertTrue(first.getHand().contains(shot));
    }

    @Test
    void huntingBowHitsEnemyHeroAfterEveryAttack() throws InvalidActionException {
        game.playCard(addToHand(first, CardLibrary.huntingBow()), PlayContext.none());
        game.attack(first.getHero(), second.getHero());
        assertEquals(20 - 2 - 1, second.getHero().getHealth());

        game.endTurn();
        game.endTurn();
        Minion enemy = placeAwakeMinion(second, CardLibrary.riverScout());
        game.attack(first.getHero(), enemy);
        // The bow breaks after its second attack, but its effect still happens.
        assertEquals(17 - 1, second.getHero().getHealth());
        assertNull(first.getHero().getWeapon());
    }

    @Test
    void shadowbladeLetsHeroPowerBeUsedAgain() throws InvalidActionException {
        Player hunter = new Player("Hunter", new Hero("Hunter", new DarkPactPower()),
                TestHelper.playerWithDeck("tmp", 30).getDeck());
        Player enemy = TestHelper.playerWithDeck("Enemy", 30);
        GameManager hunterGame = TestHelper.startedGame(hunter, enemy);
        TestHelper.giveMana(hunter, 15);
        Minion offeringA = placeAwakeMinion(hunter, CardLibrary.riverScout());
        Minion offeringB = placeAwakeMinion(hunter, CardLibrary.riverScout());
        int manaBefore = hunter.getMana().getAvailable();

        hunterGame.useHeroPower(offeringA, null);
        assertThrows(InvalidActionException.class, () -> hunterGame.useHeroPower(offeringB, null));

        Card blade = addToHand(hunter, CardLibrary.shadowblade());
        hunterGame.playCard(blade, PlayContext.none());
        hunterGame.useHeroPower(offeringB, null);
        // +1 (Dark Pact) - 4 (Shadowblade) + 1 (Dark Pact again)
        assertEquals(manaBefore + 1 - 4 + 1, hunter.getMana().getAvailable());
        assertEquals(List.of("Shadowblade"),
                hunter.getBoard().getMinions().stream().map(Minion::getName).toList());
    }

    // ---------------- Squealer ----------------

    @Test
    void plagueRatLeavesARatWhenSacrificed() throws InvalidActionException {
        Minion plague = placeAwakeMinion(first, CardLibrary.plagueRat());
        Card wraith = addToHand(first, CardLibrary.bloodWraith());
        game.playCard(wraith, PlayContext.withSacrifices(List.of(plague)));
        List<String> names = first.getBoard().getMinions().stream().map(Minion::getName).toList();
        assertEquals(List.of("Rat", "Blood Wraith"), names);
    }

    @Test
    void graveFeasterGrowsFromFriendlyDeathsAndSacrifices() throws InvalidActionException {
        Minion feaster = placeAwakeMinion(first, CardLibrary.graveFeaster()); // 3/3
        Minion ratA = placeAwakeMinion(first, CardLibrary.rat());
        Minion ratB = placeAwakeMinion(first, CardLibrary.rat());
        Minion enemy = placeAwakeMinion(second, CardLibrary.riverScout());

        game.playCard(addToHand(first, CardLibrary.bloodColossus()),
                PlayContext.withSacrifices(List.of(ratA, ratB)));
        assertEquals(3 + 2, feaster.getAttack());

        // Enemy deaths do not count.
        game.playCard(addToHand(first, CardLibrary.fireBolt()), PlayContext.withTarget(enemy));
        assertEquals(5, feaster.getAttack());
    }

    @Test
    void ratKingFillsTheBoardWithRats() throws InvalidActionException {
        List<Minion> fodder = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            fodder.add(placeAwakeMinion(first, CardLibrary.rat()));
        }
        game.playCard(addToHand(first, CardLibrary.ratKing()),
                PlayContext.withSacrifices(fodder.subList(0, 2)));
        assertEquals(Board.MAX_SIZE, first.getBoard().size());
        int rats = (int) first.getBoard().getMinions().stream()
                .filter(minion -> minion.getName().equals("Rat")).count();
        assertEquals(Board.MAX_SIZE - 1, rats);
    }

    @Test
    void ratNestSummonsTwoRats() throws InvalidActionException {
        game.playCard(addToHand(first, CardLibrary.ratNest()), PlayContext.none());
        assertEquals(2, first.getBoard().size());
    }

    @Test
    void bloodRitualDestroysOwnMinionAndDraws() throws InvalidActionException {
        Minion plague = placeAwakeMinion(first, CardLibrary.plagueRat());
        int handBefore = first.getHand().size();
        game.playCard(addToHand(first, CardLibrary.bloodRitual()), PlayContext.withTarget(plague));
        assertFalse(first.getBoard().contains(plague));
        assertEquals("Rat", first.getBoard().getMinions().getFirst().getName());
        assertEquals(handBefore + 2, first.getHand().size());
    }

    @Test
    void bloodRitualCannotTargetEnemyMinion() {
        Minion enemy = placeAwakeMinion(second, CardLibrary.riverScout());
        Card ritual = addToHand(first, CardLibrary.bloodRitual());
        assertThrows(InvalidActionException.class,
                () -> game.playCard(ritual, PlayContext.withTarget(enemy)));
        assertTrue(second.getBoard().contains(enemy));
    }

    // ---------------- Iron Knight ----------------

    @Test
    void shieldSlamSpendsAllArmorAsDamage() throws InvalidActionException {
        Minion wraith = placeAwakeMinion(second, CardLibrary.bloodWraith()); // 5/5
        first.getHero().gainArmor(6);
        game.playCard(addToHand(first, CardLibrary.shieldSlam()), PlayContext.withTarget(wraith));
        assertFalse(second.getBoard().contains(wraith));
        assertEquals(0, first.getHero().getArmor());
    }

    @Test
    void shieldSlamNeedsArmorAndAMinion() {
        Minion wraith = placeAwakeMinion(second, CardLibrary.bloodWraith());
        Card slam = addToHand(first, CardLibrary.shieldSlam());
        assertThrows(InvalidActionException.class,
                () -> game.playCard(slam, PlayContext.withTarget(wraith)));
        first.getHero().gainArmor(3);
        assertThrows(InvalidActionException.class,
                () -> game.playCard(slam, PlayContext.withTarget(second.getHero())));
        assertEquals(3, first.getHero().getArmor());
    }

    @Test
    void towerShieldGivesArmorAfterAttacking() throws InvalidActionException {
        game.playCard(addToHand(first, CardLibrary.towerShield()), PlayContext.none());
        Minion enemy = placeAwakeMinion(second, CardLibrary.rat()); // 1/1
        game.attack(first.getHero(), enemy);
        assertFalse(second.getBoard().contains(enemy));
        // The Rat hits back for 1 before the armor is gained.
        assertEquals(19, first.getHero().getHealth());
        assertEquals(2, first.getHero().getArmor());
    }

    @Test
    void ironColossusHasTauntAndGivesArmor() throws InvalidActionException {
        game.playCard(addToHand(first, CardLibrary.ironColossus()), PlayContext.none());
        assertEquals(4, first.getHero().getArmor());
        assertTrue(first.getBoard().hasTaunt());
    }
}
