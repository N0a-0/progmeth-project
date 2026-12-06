package logic.card;

/**
 * Keywords that give a minion special rules.
 * More keywords will be added later.
 */
public enum Keyword {
    /** The minion can attack on the turn it is summoned. */
    CHARGE,
    /** Enemies must attack this minion (or another Taunt minion) first. Spells ignore it. */
    TAUNT
}
