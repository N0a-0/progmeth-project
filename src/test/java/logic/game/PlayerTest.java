package logic.game;

import logic.card.CardLibrary;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerTest {

    @Test
    void drawingWithFullHandBurnsTheCard() {
        Player player = TestHelper.playerWithDeck("P", 11);
        for (int i = 0; i < Hand.MAX_SIZE; i++) {
            assertEquals(DrawResult.DRAWN, player.drawCard());
        }
        assertEquals(DrawResult.BURNED, player.drawCard());
        assertEquals(Hand.MAX_SIZE, player.getHand().size());
        assertEquals(0, player.getDeck().size());
    }

    @Test
    void drawingFromEmptyDeckLosesTheGame() {
        Player player = TestHelper.playerWithDeck("P", 0);
        assertFalse(player.hasLost());
        assertEquals(DrawResult.FATIGUE, player.drawCard());
        assertTrue(player.hasLost());
    }

    @Test
    void ownsOnlyOwnHeroAndMinions() {
        Player player = TestHelper.playerWithDeck("P", 0);
        Player other = TestHelper.playerWithDeck("O", 0);
        player.getBoard().add(CardLibrary.emberImp().createMinion(player));
        assertTrue(player.owns(player.getHero()));
        assertTrue(player.owns(player.getBoard().getMinions().getFirst()));
        assertFalse(player.owns(other.getHero()));
    }
}
