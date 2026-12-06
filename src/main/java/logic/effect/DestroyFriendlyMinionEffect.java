package logic.effect;

import logic.character.Damageable;
import logic.character.Minion;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

/**
 * Destroys one of the source player's own minions. It counts as dying,
 * so Deathrattles and "friendly minion dies" triggers happen.
 */
public class DestroyFriendlyMinionEffect implements Effect {

    @Override
    public void validateTarget(GameManager game, Player source, Damageable target)
            throws InvalidActionException {
        if (!(target instanceof Minion minion) || !source.getBoard().contains(minion)) {
            throw new InvalidActionException("Choose one of your own minions");
        }
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        if (target instanceof Minion minion) {
            minion.destroy();
        }
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }
}
