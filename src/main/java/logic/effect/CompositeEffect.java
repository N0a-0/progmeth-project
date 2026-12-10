package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

import java.util.List;

/**
 * Several effects applied one after another with the same target
 * (e.g. "Deal 1 damage. Draw a card.").
 */
public class CompositeEffect implements Effect {

    private final List<Effect> effects;

    /**
     * @param effects the effects to apply, in order (at least one)
     * @throws IllegalArgumentException if no effect is given
     */
    public CompositeEffect(Effect... effects) {
        if (effects.length == 0) {
            throw new IllegalArgumentException("A composite effect needs at least one effect");
        }
        this.effects = List.of(effects);
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        for (Effect effect : effects) {
            // Stop once the game is decided (e.g. the damage part killed the enemy hero).
            if (source.hasLost() || game.getOpponentOf(source).hasLost()) {
                return;
            }
            effect.apply(game, source, target);
        }
    }

    @Override
    public void validateTarget(GameManager game, Player source, Damageable target)
            throws InvalidActionException {
        for (Effect effect : effects) {
            effect.validateTarget(game, source, target);
        }
    }

    /** Needs a target if any of its parts needs one. */
    @Override
    public boolean requiresTarget() {
        for (Effect effect : effects) {
            if (effect.requiresTarget()) {
                return true;
            }
        }
        return false;
    }

    /** @return the parts of this effect, in order (read-only) */
    public List<Effect> getEffects() {
        return effects;
    }
}
