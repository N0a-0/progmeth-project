package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;
import logic.card.MinionCard;
import logic.card.PlayContext;
import logic.character.Minion;
import logic.effect.SummonMinionEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for Battlecry and Deathrattle effects on minions. */
class MinionEffectTest {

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

    // ---------------- Battlecry ----------------

    @Test
    void targetedBattlecryDamagesChosenTarget() throws InvalidActionException {
        Card imp = addToHand(first, CardLibrary.emberImp());
        game.playCard(imp, PlayContext.withTarget(second.getHero()));
        assertEquals(19, second.getHero().getHealth());
        assertEquals(1, first.getBoard().size());
    }

    @Test
    void targetedBattlecryCanKillAMinion() throws InvalidActionException {
        Minion enemy = placeAwakeMinion(second, CardLibrary.boneRat()); // 1/1
        Card imp = addToHand(first, CardLibrary.emberImp());
        game.playCard(imp, PlayContext.withTarget(enemy));
        assertFalse(second.getBoard().contains(enemy));
        // Bone Rat's Deathrattle hits the hero of the player who killed it.
        assertEquals(19, first.getHero().getHealth());
    }

    @Test
    void targetedBattlecryNeedsATarget() {
        Card imp = addToHand(first, CardLibrary.emberImp());
        int manaBefore = first.getMana().getAvailable();
        assertThrows(InvalidActionException.class, () -> game.playCard(imp, PlayContext.none()));
        // A rejected play costs nothing and keeps the card in hand.
        assertTrue(first.getHand().contains(imp));
        assertEquals(manaBefore, first.getMana().getAvailable());
    }

    @Test
    void untargetedBattlecryTriggersOnPlay() throws InvalidActionException {
        Card guardian = addToHand(first, CardLibrary.stoneGuardian());
        game.playCard(guardian, PlayContext.none());
        assertEquals(3, first.getHero().getArmor());
    }

    @Test
    void battlecryDoesNotTriggerWhenSummonedByAnEffect() {
        new SummonMinionEffect(CardLibrary.stoneGuardian()).apply(game, first, null);
        assertEquals(1, first.getBoard().size());
        assertEquals(0, first.getHero().getArmor());
    }

    @Test
    void bloodCostBattlecryUsesSacrificesAndTarget() throws InvalidActionException {
        List<Minion> fodder = List.of(
                placeAwakeMinion(first, CardLibrary.riverScout()),
                placeAwakeMinion(first, CardLibrary.riverScout()),
                placeAwakeMinion(first, CardLibrary.riverScout()));
        Card king = addToHand(first, CardLibrary.ancientBloodKing());
        game.playCard(king, new PlayContext(second.getHero(), fodder));
        assertEquals(17, second.getHero().getHealth());
        assertEquals(1, first.getBoard().size());
    }

    @Test
    void cannotTargetASacrificedMinion() {
        List<Minion> fodder = List.of(
                placeAwakeMinion(first, CardLibrary.riverScout()),
                placeAwakeMinion(first, CardLibrary.riverScout()),
                placeAwakeMinion(first, CardLibrary.riverScout()));
        Card king = addToHand(first, CardLibrary.ancientBloodKing());
        assertThrows(InvalidActionException.class,
                () -> game.playCard(king, new PlayContext(fodder.getFirst(), fodder)));
    }

    // ---------------- Deathrattle ----------------

    @Test
    void deathrattleSummonsPupsWhenKilled() {
        Minion colossus = placeAwakeMinion(first, CardLibrary.bloodColossus());
        colossus.takeDamage(100);
        game.processDeaths();
        List<Minion> board = first.getBoard().getMinions();
        assertEquals(2, board.size());
        assertEquals("Hound Pup", board.get(0).getName());
    }

    @Test
    void deathrattleSummonStopsWhenBoardIsFull() {
        Minion colossus = placeAwakeMinion(first, CardLibrary.bloodColossus());
        for (int i = 0; i < Board.MAX_SIZE - 1; i++) {
            placeAwakeMinion(first, CardLibrary.riverScout());
        }
        colossus.takeDamage(100);
        game.processDeaths();
        // One slot opened up, so only one of the two pups fits.
        assertEquals(Board.MAX_SIZE, first.getBoard().size());
    }

    @Test
    void sacrificingTriggersDeathrattle() throws InvalidActionException {
        Minion rat = placeAwakeMinion(first, CardLibrary.boneRat());
        Card wraith = addToHand(first, CardLibrary.bloodWraith());
        game.playCard(wraith, PlayContext.withSacrifices(List.of(rat)));
        assertEquals(19, second.getHero().getHealth());
    }

    // ---------------- Blood cost check ----------------

    @Test
    void bloodCostCardNeedsEnoughMinionsOnBoard() {
        MinionCard colossus = CardLibrary.bloodColossus(); // blood cost 2
        assertFalse(colossus.hasEnoughSacrifices(first));

        placeAwakeMinion(first, CardLibrary.riverScout());
        assertFalse(colossus.hasEnoughSacrifices(first));

        placeAwakeMinion(first, CardLibrary.riverScout());
        assertTrue(colossus.hasEnoughSacrifices(first));
    }

    @Test
    void minionWithoutBloodCostNeedsNoSacrifices() {
        assertTrue(CardLibrary.riverScout().hasEnoughSacrifices(first));
    }
}
