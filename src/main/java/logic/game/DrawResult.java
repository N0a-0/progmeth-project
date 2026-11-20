package logic.game;

/** What happened when a player tried to draw a card. */
public enum DrawResult {
    /** The card went into the hand. */
    DRAWN,
    /** The hand was full, so the card was destroyed. */
    BURNED,
    /** The deck was empty, so the player loses. */
    FATIGUE
}
