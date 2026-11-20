package logic.character;

import logic.game.GameManager;
import logic.game.Player;

/**
 * Base class of hero powers. Each hero power costs mana and can be used
 * once per turn. Concrete powers implement {@link #activate}.
 */
public abstract class HeroPower {

    private final String name;
    private final int manaCost;
    private boolean usedThisTurn;

    protected HeroPower(String name, int manaCost) {
        if (manaCost < 0) {
            throw new IllegalArgumentException("Mana cost must not be negative");
        }
        this.name = name;
        this.manaCost = manaCost;
    }

    /** Applies the hero power's result. */
    protected abstract void activate(GameManager game, Player owner, Damageable target);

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
}
