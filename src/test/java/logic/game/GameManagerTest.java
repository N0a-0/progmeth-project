package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;
import logic.card.MinionCard;
import logic.card.PlayContext;
import logic.character.Minion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the main game flow in {@link GameManager}.
 * <p>
 * Covers starting hands and The Coin, passing the turn and gaining mana,
 * paying mana, summoning sickness and Charge, combat damage on both sides,
 * blood cost (correct number of sacrifices, own minions only, works on a full
 * board, Deathrattle resolves before the new minion is placed) and ending the
 * game when a hero dies. These are the core rules every turn depends on.
 */
class GameManagerTest {

    private Player first;
    private Player second;
    private GameManager game;

    @BeforeEach
    void setUp() throws InvalidActionException {
        first = TestHelper.playerWithDeck("P1", 30);
        second = TestHelper.playerWithDeck("P2", 30);
        game = TestHelper.startedGame(first, second);
    }

    /** Puts a minion straight onto the board, already awake. */
    private Minion placeAwakeMinion(Player owner, MinionCard card) {
        Minion minion = card.createMinion(owner);
        owner.getBoard().add(minion);
        minion.resetForNewTurn();
        return minion;
    }

    private Card addToHand(Player player, Card card) {
        player.getHand().add(card);
        return card;
    }

    @Test
    void startingHandsAndCoin() {
        // First player drew 1 extra card at the start of turn 1.
        assertEquals(GameManager.FIRST_PLAYER_START_CARDS + 1, first.getHand().size());
        // Second player has 4 cards + The Coin.
        assertEquals(GameManager.SECOND_PLAYER_START_CARDS + 1, second.getHand().size());
        assertTrue(second.getHand().getCards().stream().anyMatch(c -> c.getName().equals("The Coin")));
        assertEquals(1, first.getMana().getCrystals());
    }

    @Test
    void endTurnPassesTurnAndGivesMana() throws InvalidActionException {
        game.endTurn();
        assertSame(second, game.getCurrentPlayer());
        assertEquals(1, second.getMana().getAvailable());
    }

    @Test
    void cannotPlayCardWithoutEnoughMana() {
        Card stormLord = addToHand(first, CardLibrary.stormLord());
        assertThrows(InvalidActionException.class, () -> game.playCard(stormLord, PlayContext.none()));
    }

    @Test
    void newMinionHasSummoningSickness() throws InvalidActionException {
        Card scout = addToHand(first, CardLibrary.riverScout());
        game.playCard(scout, PlayContext.none());
        Minion minion = first.getBoard().getMinions().getFirst();
        assertFalse(minion.canAttack());
    }

    @Test
    void chargeMinionCanAttackImmediately() throws InvalidActionException {
        TestHelper.giveMana(first, 5);
        Card raider = addToHand(first, CardLibrary.swiftRaider());
        game.playCard(raider, PlayContext.none());
        Minion minion = first.getBoard().getMinions().getFirst();
        game.attack(minion, second.getHero());
        assertEquals(18, second.getHero().getHealth());
    }

    @Test
    void minionsExchangeDamage() throws InvalidActionException {
        Minion attacker = placeAwakeMinion(first, CardLibrary.ironSquire());   // 2/3
        Minion defender = placeAwakeMinion(second, CardLibrary.riverScout());  // 2/1
        game.attack(attacker, defender);
        assertEquals(1, attacker.getHealth());
        assertFalse(second.getBoard().contains(defender));
    }

    @Test
    void bloodCostRequiresCorrectNumberOfSacrifices() {
        TestHelper.giveMana(first, 5);
        Card wraith = addToHand(first, CardLibrary.bloodWraith());
        assertThrows(InvalidActionException.class, () -> game.playCard(wraith, PlayContext.none()));
    }

    @Test
    void bloodCostSacrificesMinionAndSummons() throws InvalidActionException {
        TestHelper.giveMana(first, 5);
        Minion fodder = placeAwakeMinion(first, CardLibrary.emberImp());
        Card wraith = addToHand(first, CardLibrary.bloodWraith());
        game.playCard(wraith, PlayContext.withSacrifices(List.of(fodder)));
        assertFalse(first.getBoard().contains(fodder));
        assertEquals(1, first.getBoard().size());
        assertEquals("Blood Wraith", first.getBoard().getMinions().getFirst().getName());
    }

    @Test
    void bloodCostWorksOnFullBoard() throws InvalidActionException {
        TestHelper.giveMana(first, 5);
        for (int i = 0; i < Board.MAX_SIZE; i++) {
            placeAwakeMinion(first, CardLibrary.emberImp());
        }
        Minion fodder = first.getBoard().getMinions().getFirst();
        Card wraith = addToHand(first, CardLibrary.bloodWraith());
        game.playCard(wraith, PlayContext.withSacrifices(List.of(fodder)));
        assertEquals(Board.MAX_SIZE, first.getBoard().size());
    }

    @Test
    void sacrificeTriggersDeathrattleBeforeSummon() throws InvalidActionException {
        TestHelper.giveMana(first, 5);
        Minion hound = placeAwakeMinion(first, CardLibrary.graveHound()); // summons a pup on death
        Card wraith = addToHand(first, CardLibrary.bloodWraith());
        game.playCard(wraith, PlayContext.withSacrifices(List.of(hound)));
        List<Minion> board = first.getBoard().getMinions();
        assertEquals(2, board.size());
        assertEquals("Hound Pup", board.get(0).getName());
        assertEquals("Blood Wraith", board.get(1).getName());
    }

    @Test
    void cannotSacrificeEnemyMinion() {
        TestHelper.giveMana(first, 5);
        Minion enemy = placeAwakeMinion(second, CardLibrary.emberImp());
        Card wraith = addToHand(first, CardLibrary.bloodWraith());
        assertThrows(InvalidActionException.class,
                () -> game.playCard(wraith, PlayContext.withSacrifices(List.of(enemy))));
    }

    @Test
    void killingHeroEndsGame() throws InvalidActionException {
        second.getHero().takeDamage(18);
        TestHelper.giveMana(first, 5);
        Card bolt = addToHand(first, CardLibrary.fireBolt());
        game.playCard(bolt, PlayContext.withTarget(second.getHero()));
        assertTrue(game.isGameOver());
        assertSame(first, game.getWinner());
    }
}
