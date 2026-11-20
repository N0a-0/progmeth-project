package logic.card;

/**
 * Rarity of a card. The rarity decides how many copies of the same card
 * are allowed in one deck.
 */
public enum Rarity {
    COMMON(2),
    RARE(2),
    EPIC(2),
    LEGENDARY(1);

    private final int maxCopies;

    Rarity(int maxCopies) {
        this.maxCopies = maxCopies;
    }

    /** @return maximum number of copies with this rarity allowed in a deck */
    public int getMaxCopies() {
        return maxCopies;
    }
}
