package logic.character;

import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

/**
 * Base class of hero powers. Each hero power costs mana and can be used
 * once per turn. Concrete powers implement {@link #activate}.
 */
public abstract class HeroPower {

    private final String name;
    private final int manaCost;
    private final String description;
    private boolean usedThisTurn;

    protected HeroPower(String name, int manaCost, String description) {
        if (manaCost < 0) {
            throw new IllegalArgumentException("Mana cost must not be negative");
        }
        this.name = name;
        this.manaCost = manaCost;
        this.description = description;
    }

    protected HeroPower(String name, int manaCost) {
        this(name, manaCost, "");
    }

    /** Applies the hero power's result. */
    protected abstract void activate(GameManager game, Player owner, Damageable target);

    /**
     * Checks extra conditions before the power is used (for example a free board slot).
     * GameManager calls this before mana is spent, so a refused power costs nothing.
     * The default has no extra condition.
     *
     * @throws InvalidActionException if the power cannot be used right now
     */
    public void validate(GameManager game, Player owner) throws InvalidActionException {
        // No extra condition by default.
    }

    /** @return true if this power needs the player to choose a target */
    public boolean requiresTarget() {
        return false;
    }

    /** Uses the power and marks it as used. Validation is done by GameManager. */
    public final void use(GameManager game, Player owner, Damageable target) {
        activate(game, owner, target);
        usedThisTurn = true;
    }

    public void resetForNewTurn() {
        usedThisTurn = false;
    }

    public boolean isUsedThisTurn() {
        return usedThisTurn;
    }

    public String getName() {
        return name;
    }

    public int getManaCost() {
        return manaCost;
    }

    /** @return short text that explains what the power does (shown to the player) */
    public String getDescription() {
        return description;
    }
}
