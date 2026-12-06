package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

/**
 * A reusable game effect. Spells, battlecries, deathrattles and end-of-turn abilities
 * all hold an Effect, so the same effect class can be shared by many cards.
 */
public interface Effect {

    /**
     * Applies the effect.
     *
     * @param game   the running game
     * @param source the player who owns the card that caused this effect
     * @param target chosen target, or {@code null} if the effect needs none
     */
    void apply(GameManager game, Player source, Damageable target);

    /**
     * Checks that the chosen target is allowed (e.g. "a minion" or "a friendly minion").
     * Called before mana is spent. By default every living target is allowed.
     *
     * @throws InvalidActionException if the target is not allowed
     */
    default void validateTarget(GameManager game, Player source, Damageable target)
            throws InvalidActionException {
        // Any target is allowed by default.
    }

    /** @return true if the player must choose a target for this effect */
    default boolean requiresTarget() {
        return false;
    }
}
