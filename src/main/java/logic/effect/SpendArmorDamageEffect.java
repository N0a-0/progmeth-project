package logic.effect;

import logic.character.Damageable;
import logic.character.Minion;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

/**
 * Removes all of the source hero's armor and deals that much damage to a minion
 * (used by Shield Slam). Spending the armor keeps it from being free removal.
 */
public class SpendArmorDamageEffect implements Effect {

    @Override
    public void validateTarget(GameManager game, Player source, Damageable target)
            throws InvalidActionException {
        if (!(target instanceof Minion)) {
            throw new InvalidActionException("Choose a minion");
        }
        if (source.getHero().getArmor() <= 0) {
            throw new InvalidActionException("You have no armor to spend");
        }
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        int damage = source.getHero().removeAllArmor();
        if (target != null) {
            target.takeDamage(damage);
        }
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }
}
