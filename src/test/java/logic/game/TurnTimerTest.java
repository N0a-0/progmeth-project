package logic.game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the turn time limit in {@link TurnTimer}.
 * <p>
 * The first two turns get 45 seconds and later turns 75 seconds. The countdown
 * reports running out only once, does not count while stopped, restarts with
 * the new limit, and the time is shown as m:ss.
 */
class TurnTimerTest {

    @Test
    void firstTwoTurnsGetFortyFiveSeconds() {
        assertEquals(45, TurnTimer.timeLimitFor(1));
        assertEquals(45, TurnTimer.timeLimitFor(2));
    }

    @Test
    void laterTurnsGetSeventyFiveSeconds() {
        assertEquals(75, TurnTimer.timeLimitFor(3));
        assertEquals(75, TurnTimer.timeLimitFor(20));
    }

    @Test
    void invalidTurnNumberIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> TurnTimer.timeLimitFor(0));
    }

    @Test
    void tickCountsDownAndReportsExpiryOnce() {
        TurnTimer timer = new TurnTimer();
        timer.start(1);
        assertFalse(timer.tick(44));
        assertEquals(1, timer.getRemainingSeconds());
        assertTrue(timer.tick(1));
        assertTrue(timer.isExpired());
        assertFalse(timer.isRunning());
        // Further ticks after expiry must not report expiry again.
        assertFalse(timer.tick(1));
    }

    @Test
    void stoppedTimerDoesNotCountDown() {
        TurnTimer timer = new TurnTimer();
        timer.start(3);
        timer.stop();
        assertFalse(timer.tick(10));
        assertEquals(75, timer.getRemainingSeconds());
        assertFalse(timer.isExpired());
    }

    @Test
    void restartResetsTheTime() {
        TurnTimer timer = new TurnTimer();
        timer.start(1);
        timer.tick(45);
        timer.start(3);
        assertEquals(75, timer.getRemainingSeconds());
        assertTrue(timer.isRunning());
        assertEquals(1.0, timer.getProgress());
    }

    @Test
    void formatShowsMinutesAndSeconds() {
        assertEquals("1:15", TurnTimer.format(75));
        assertEquals("0:45", TurnTimer.format(45));
        assertEquals("0:05", TurnTimer.format(5));
        assertEquals("0:00", TurnTimer.format(-3));
    }
}
