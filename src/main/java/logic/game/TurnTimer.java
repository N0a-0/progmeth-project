package logic.game;

/**
 * Countdown for one turn. Turns 1-2 (the first turn of each player) get
 * 45 seconds, every later turn gets 75 seconds. When the time runs out,
 * the GUI ends the turn.
 *
 * This class has no JavaFX code, so it can be unit tested.
 * The GUI calls {@link #tick(int)} once per second.
 */
public class TurnTimer {

    /** Time limit in seconds for the first {@link #EARLY_TURN_COUNT} turns. */
    public static final int EARLY_TURN_SECONDS = 45;
    /** Time limit in seconds for every later turn. */
    public static final int NORMAL_TURN_SECONDS = 75;
    /** Turns with number up to this value use the early time limit. */
    public static final int EARLY_TURN_COUNT = 2;

    private int timeLimit;
    private int remainingSeconds;
    private boolean running;

    /**
     * @param turnNumber game turn number, starting from 1
     * @return time limit in seconds for that turn
     */
    public static int timeLimitFor(int turnNumber) {
        if (turnNumber < 1) {
            throw new IllegalArgumentException("Turn number starts from 1");
        }
        return (turnNumber <= EARLY_TURN_COUNT) ? EARLY_TURN_SECONDS : NORMAL_TURN_SECONDS;
    }

    /** Formats seconds as m:ss, e.g. 75 -> "1:15". */
    public static String format(int seconds) {
        int safe = Math.max(0, seconds);
        return (safe / 60) + ":" + String.format("%02d", safe % 60);
    }

    /** Starts a new countdown for the given turn. */
    public void start(int turnNumber) {
        timeLimit = timeLimitFor(turnNumber);
        remainingSeconds = timeLimit;
        running = true;
    }

    /**
     * Counts down by the given number of seconds.
     *
     * @return true only on the tick where the time runs out
     */
    public boolean tick(int seconds) {
        if (!running || seconds <= 0) {
            return false;
        }
        remainingSeconds = Math.max(0, remainingSeconds - seconds);
        if (remainingSeconds == 0) {
            running = false;
            return true;
        }
        return false;
    }

    /** Stops the countdown without running out (e.g. the player pressed End Turn). */
    public void stop() {
        running = false;
    }

    /** @return true while the countdown is going */
    public boolean isRunning() {
        return running;
    }

    /** @return true if the last countdown ran out (false if it was stopped early) */
    public boolean isExpired() {
        return timeLimit > 0 && remainingSeconds == 0;
    }

    /** @return seconds left in the current turn */
    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    /** @return time limit of the current turn in seconds (0 before the first start) */
    public int getTimeLimit() {
        return timeLimit;
    }

    /** @return remaining time as a fraction from 1.0 (full) to 0.0 (empty) */
    public double getProgress() {
        return (timeLimit == 0) ? 0.0 : (double) remainingSeconds / timeLimit;
    }
}
