package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;
import logic.card.MinionCard;
import logic.card.PlayContext;
import logic.card.SpellCard;
import logic.character.Minion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for the Flame Mage spell-combo cards and the spell counter. */
class FlameMageCardTest {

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

    private int enemyHealth() {
        return second.getHero().getHealth();
    }

    // ---------------- Spell counter ----------------

    @Test
    void onlySpellsAreCountedAndCounterResetsNextTurn() throws InvalidActionException {
        game.playCard(addToHand(first, CardLibrary.fireBolt()), PlayContext.withTarget(second.getHero()));
        game.playCard(addToHand(first, CardLibrary.emberImp()), PlayContext.withTarget(second.getHero()));
        assertEquals(1, first.getSpellsCastThisTurn());

        game.endTurn();
        game.endTurn();
        assertEquals(0, first.getSpellsCastThisTurn());
    }

    // ---------------- Combustion ----------------

    @Test
    void combustionDealsTwoDamagePerOtherSpell() throws InvalidActionException {
        game.playCard(addToHand(first, CardLibrary.kindle()), PlayContext.withTarget(second.getHero()));
        game.playCard(addToHand(first, CardLibrary.fireBolt()), PlayContext.withTarget(second.getHero()));
        game.playCard(addToHand(first, CardLibrary.combustion()), PlayContext.none());
        // 1 (Kindle) + 3 (Fire Bolt) + 2 x 2 (Combustion)
        assertEquals(20 - 1 - 3 - 4, enemyHealth());
        assertEquals(3, first.getSpellsCastThisTurn());
    }

    @Test
    void combustionAloneDealsNoDamage() throws InvalidActionException {
        game.playCard(addToHand(first, CardLibrary.combustion()), PlayContext.none());
        assertEquals(20, enemyHealth());
    }

    @Test
    void combustionIsCappedAtEight() throws InvalidActionException {
        for (int i = 0; i < 6; i++) {
            first.recordSpellCast();
        }
        game.playCard(addToHand(first, CardLibrary.combustion()), PlayContext.none());
        assertEquals(12, enemyHealth());
    }

    @Test
    void combustionIsAbsorbedByArmor() throws InvalidActionException {
        second.getHero().gainArmor(5);
        first.recordSpellCast();
        first.recordSpellCast();
        game.playCard(addToHand(first, CardLibrary.combustion()), PlayContext.none());
        assertEquals(20, enemyHealth());
        assertEquals(1, second.getHero().getArmor());
    }

    // ---------------- Spark Adept ----------------

    @Test
    void sparkAdeptGainsAttackOnlyFromSpells() throws InvalidActionException {
        Minion adept = placeAwakeMinion(first, CardLibrary.sparkAdept());
        game.playCard(addToHand(first, CardLibrary.stoneSkin()), PlayContext.none());
        game.playCard(addToHand(first, CardLibrary.fireBolt()), PlayContext.withTarget(second.getHero()));
        game.playCard(addToHand(first, CardLibrary.emberImp()), PlayContext.withTarget(second.getHero()));
        assertEquals(1 + 2, adept.getAttack());
    }

    @Test
    void enemySpellsDoNotBuffSparkAdept() throws InvalidActionException {
        Minion enemyAdept = placeAwakeMinion(second, CardLibrary.sparkAdept());
        game.playCard(addToHand(first, CardLibrary.stoneSkin()), PlayContext.none());
        assertEquals(1, enemyAdept.getAttack());
    }

    @Test
    void sparkAdeptKilledBySpellDoesNotTrigger() throws InvalidActionException {
        Minion adept = placeAwakeMinion(first, CardLibrary.sparkAdept());
        game.playCard(addToHand(first, CardLibrary.fireBolt()), PlayContext.withTarget(adept));
        assertFalse(first.getBoard().contains(adept));
        assertEquals(1, adept.getAttack());
    }

    // ---------------- Archmage of Embers ----------------

    @Test
    void archmageAddsCinderAfterEachSpell() throws InvalidActionException {
        placeAwakeMinion(first, CardLibrary.archmageOfEmbers());
        int handBefore = first.getHand().size();
        game.playCard(addToHand(first, CardLibrary.stoneSkin()), PlayContext.none());

        assertEquals(handBefore + 1, first.getHand().size());
        Card cinder = first.getHand().getCards().getLast();
        assertEquals("Cinder", cinder.getName());

        // Casting the Cinder creates the next Cinder.
        game.playCard(cinder, PlayContext.withTarget(second.getHero()));
        assertEquals(19, enemyHealth());
        assertEquals(handBefore + 1, first.getHand().size());
        assertEquals(2, first.getSpellsCastThisTurn());
    }

    @Test
    void archmageCinderIsBurnedWhenHandIsFull() throws InvalidActionException {
        placeAwakeMinion(first, CardLibrary.archmageOfEmbers());
        Card kindle = addToHand(first, CardLibrary.kindle());
        while (!first.getHand().isFull()) {
            first.getHand().add(CardLibrary.emberImp());
        }
        // Kindle leaves (9 cards), its draw refills the hand (10), so the Cinder is burned.
        game.playCard(kindle, PlayContext.withTarget(second.getHero()));
        assertEquals(Hand.MAX_SIZE, first.getHand().size());
        assertTrue(first.getHand().getCards().stream().noneMatch(c -> c.getName().equals("Cinder")));
    }

    // ---------------- Cinder Scholar ----------------

    @Test
    void cinderScholarDrawsASpellFromTheDeck() throws InvalidActionException {
        Card bolt = CardLibrary.fireBolt();
        first.getDeck().returnAndShuffle(List.of(bolt), new Random(1));
        int deckBefore = first.getDeck().size();

        game.playCard(addToHand(first, CardLibrary.cinderScholar()), PlayContext.none());
        assertTrue(first.getHand().contains(bolt));
        assertEquals(deckBefore - 1, first.getDeck().size());
    }

    @Test
    void cinderScholarWithoutSpellsInDeckDrawsNothing() throws InvalidActionException {
        int deckBefore = first.getDeck().size();
        int handBefore = first.getHand().size();
        game.playCard(addToHand(first, CardLibrary.cinderScholar()), PlayContext.none());
        assertEquals(deckBefore, first.getDeck().size());
        assertEquals(handBefore, first.getHand().size());
        assertFalse(first.hasLost());
    }

    // ---------------- Kindle and Flame Wave ----------------

    @Test
    void kindleDealsDamageAndDraws() throws InvalidActionException {
        int handBefore = first.getHand().size();
        game.playCard(addToHand(first, CardLibrary.kindle()), PlayContext.withTarget(second.getHero()));
        assertEquals(19, enemyHealth());
        assertEquals(handBefore + 1, first.getHand().size());
    }

    @Test
    void flameWaveHitsOnlyEnemyMinions() throws InvalidActionException {
        Minion mine = placeAwakeMinion(first, CardLibrary.riverScout());     // 2/1
        Minion enemyScout = placeAwakeMinion(second, CardLibrary.riverScout()); // 2/1
        Minion enemySquire = placeAwakeMinion(second, CardLibrary.ironSquire()); // 2/3

        game.playCard(addToHand(first, CardLibrary.flameWave()), PlayContext.none());
        assertTrue(first.getBoard().contains(mine));
        assertFalse(second.getBoard().contains(enemyScout));
        assertEquals(2, enemySquire.getHealth());
        assertEquals(20, enemyHealth());
    }

    // ---------------- Deck ----------------

    @Test
    void flameMageHasCombustionDeckWithManySpells() {
        HeroDefinition mage = HeroRoster.getHeroes().stream()
                .filter(hero -> hero.getName().equals("Flame Mage"))
                .findFirst().orElseThrow();
        DeckDefinition combustion = mage.getDecks().stream()
                .filter(deck -> deck.getName().equals("Combustion"))
                .findFirst().orElseThrow();

        Deck deck = combustion.createDeck();
        int spells = 0;
        while (!deck.isEmpty()) {
            if (deck.draw() instanceof SpellCard) {
                spells++;
            }
        }
        assertEquals(11, spells);
    }
}
