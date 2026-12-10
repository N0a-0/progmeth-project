package logic.character;

/**
 * Anything that has health and can be damaged or healed
 * (heroes and minions). Spells target objects through this interface.
 */
public interface Damageable {

    /** @return current health */
    int getHealth();

    /** @return maximum health; healing never goes above it */
    int getMaxHealth();

    /** Reduces health by the given amount; ignored if {@code amount <= 0}. */
    void takeDamage(int amount);

    /** Restores health by the given amount, never above max health. */
    void heal(int amount);

    /** @return true if health has reached 0 or the object was destroyed */
    boolean isDead();
}
