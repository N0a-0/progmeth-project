package logic.character;

import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

/**
 * Base class of hero powers. Every hero power in this game is a
 * <b>Blood Offering</b>: the player sacrifices one of their own minions,
 * then gets a result that depends on the hero (and often on the stats
 * of the sacrificed minion). A hero power costs mana and can be used once per turn.
 *
 * <p>{@link #use} is a template method: it always sacrifices the minion first
 * (so its Deathrattle resolves), then calls {@link #activate}, which each
 * concrete power implements.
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

    /**
     * Applies the hero power's result after the offering has died.
     *
     * @param offering the sacrificed minion; it is no longer on the board, but its
     *                 attack and health are still the values it had when sacrificed
     * @param target   the chosen target, or {@code null} if {@link #requiresTarget()} is false
     */
    protected abstract void activate(GameManager game, Player owner, Minion offering, Damageable target);

    /**
     * Checks that the power can be used with these choices.
     * GameManager calls this before mana is spent, so a refused power costs nothing.
     * Subclasses may override to add conditions, but should call {@code super.validate}.
     *
     * @throws InvalidActionException if the offering or the target is not valid
     */
    public void validate(GameManager game, Player owner, Minion offering, Damageable target)
            throws InvalidActionException {
        if (offering == null || offering.isDead() || !owner.getBoard().contains(offering)) {
            throw new InvalidActionException("Choose one of your minions to sacrifice");
        }
        if (requiresTarget()) {
            if (target == null || target.isDead()) {
                throw new InvalidActionException("Choose a valid target");
            }
            if (target == offering) {
                throw new InvalidActionException("You cannot target the minion you sacrifice");
            }
        }
    }

    /** @return true if this power also needs the player to choose a target */
    public boolean requiresTarget() {
        return false;
    }

    /**
     * Sacrifices the offering, resolves its death (Deathrattle and triggers),
     * then applies the power and marks it as used. Validation is done by GameManager.
     */
    public final void use(GameManager game, Player owner, Minion offering, Damageable target) {
        offering.destroy();
        game.processDeaths();
        activate(game, owner, offering, target);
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
