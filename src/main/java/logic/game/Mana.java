package logic.game;

/**
 * Mana crystals of one player.
 * Gains 1 crystal per turn up to 10 (cards may raise the cap up to 20),
 * and refills fully at the start of each of the owner's turns.
 */
public class Mana {

    /** Normal maximum number of mana crystals. */
    public static final int NORMAL_MAX = 10;
    /** Highest possible crystal cap, and the most mana that can be available at once. */
    public static final int ABSOLUTE_MAX = 20;

    private int crystals;
    private int available;
    private int crystalCap = NORMAL_MAX;

    /** Adds one mana crystal (start of turn), up to the current cap. */
    public void gainCrystal() {
        if (crystals < crystalCap) {
            crystals++;
        }
    }

    /** Refills available mana to the number of crystals. */
    public void refill() {
        available = crystals;
    }

    /** @return true if at least {@code cost} mana is available */
    public boolean canAfford(int cost) {
        return cost <= available;
    }

    /** @throws IllegalStateException if there is not enough mana */
    public void spend(int cost) {
        if (cost < 0) {
            throw new IllegalArgumentException("Cost must not be negative");
        }
        if (!canAfford(cost)) {
            throw new IllegalStateException("Not enough mana");
        }
        available -= cost;
    }

    /** Adds mana for this turn only (e.g. The Coin). */
    public void addTemporary(int amount) {
        if (amount > 0) {
            available = Math.min(ABSOLUTE_MAX, available + amount);
        }
    }

    /** Raises the crystal cap above 10 (for special cards), never above 20. */
    public void raiseCap(int newCap) {
        crystalCap = Math.max(crystalCap, Math.min(ABSOLUTE_MAX, newCap));
    }

    /** @return number of mana crystals (available mana is refilled to this value each turn) */
    public int getCrystals() {
        return crystals;
    }

    /** @return mana that can still be spent this turn */
    public int getAvailable() {
        return available;
    }

    /** @return the most crystals the player can have (10 unless a card raised it) */
    public int getCrystalCap() {
        return crystalCap;
    }
}
