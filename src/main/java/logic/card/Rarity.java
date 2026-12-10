package logic.card;

/**
 * Rarity of a card. The rarity decides how many copies of the same card
 * are allowed in one deck.
 */
public enum Rarity {
    /** Up to 2 copies in a deck. */
    COMMON(2),
    /** Up to 2 copies in a deck. */
    RARE(2),
    /** Up to 2 copies in a deck. */
    EPIC(2),
    /** Only 1 copy in a deck. */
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
