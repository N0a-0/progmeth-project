package logic.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManaTest {

    @Test
    void crystalsStopAtTen() {
        Mana mana = new Mana();
        for (int i = 0; i < 15; i++) {
            mana.gainCrystal();
        }
        assertEquals(Mana.NORMAL_MAX, mana.getCrystals());
    }

    @Test
    void raisedCapAllowsMoreThanTenButNotMoreThanTwenty() {
        Mana mana = new Mana();
        mana.raiseCap(25);
        for (int i = 0; i < 30; i++) {
            mana.gainCrystal();
        }
        assertEquals(Mana.ABSOLUTE_MAX, mana.getCrystals());
    }

    @Test
    void refillAndSpend() {
        Mana mana = new Mana();
        mana.gainCrystal();
        mana.gainCrystal();
        mana.refill();
        assertTrue(mana.canAfford(2));
        mana.spend(2);
        assertEquals(0, mana.getAvailable());
        assertFalse(mana.canAfford(1));
        assertThrows(IllegalStateException.class, () -> mana.spend(1));
    }

    @Test
    void temporaryManaDoesNotAddCrystals() {
        Mana mana = new Mana();
        mana.addTemporary(1);
        assertEquals(1, mana.getAvailable());
        assertEquals(0, mana.getCrystals());
    }
}
