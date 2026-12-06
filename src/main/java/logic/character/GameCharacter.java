package logic.character;

import logic.effect.Effect;

/**
 * Common base of heroes and minions: both have health, can be damaged,
 * and can attack once per turn.
 */
public abstract class GameCharacter implements Damageable, Attacker {

    /** Number of attacks a character may make in one turn. */
    public static final int ATTACKS_PER_TURN = 1;

    private final String name;
    private final int maxHealth;
    private int health;
    private int attacksThisTurn;

    protected GameCharacter(String name, int maxHealth) {
        if (maxHealth <= 0) {
            throw new IllegalArgumentException("Max health must be > 0");
        }
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    /**
     * Extra condition for attacking that depends on the subclass
     * (e.g. a hero needs a weapon, a minion must not be asleep).
     */
    protected abstract boolean isReadyToAttack();

    @Override
    public boolean canAttack() {
        return !isDead()
                && getAttack() > 0
                && attacksThisTurn < ATTACKS_PER_TURN
                && isReadyToAttack();
    }

    @Override
    public void onAttackPerformed() {
        attacksThisTurn++;
    }

    /**
     * @return effect applied after this character attacks (e.g. from a weapon),
     *         or {@code null}. Characters have none by default.
     */
    public Effect getAfterAttackEffect() {
        return null;
    }

    /** Resets per-turn state at the start of the owner's turn. */
    public void resetForNewTurn() {
        attacksThisTurn = 0;
    }

    @Override
    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }
        health = Math.max(0, health - amount);
    }

    @Override
    public void heal(int amount) {
        if (amount <= 0 || isDead()) {
            return;
        }
        health = Math.min(maxHealth, health + amount);
    }

    @Override
    public boolean isDead() {
        return health <= 0;
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    public String getName() {
        return name;
    }

    protected int getAttacksThisTurn() {
        return attacksThisTurn;
    }

    @Override
    public String toString() {
        return name + " [" + getAttack() + "/" + health + "]";
    }
}
