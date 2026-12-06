package logic.character;

import logic.game.GameManager;
import logic.game.Player;

/**
 * Flame Mage's hero power: deal 1 damage to a target chosen by the player
 * (any hero or minion, on either side).
 */
public class FireSparkPower extends HeroPower {

    private static final int DAMAGE = 1;

    public FireSparkPower() {
        super("Fire Spark", 2, "Deal " + DAMAGE + " damage to a target.");
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }

    @Override
    protected void activate(GameManager game, Player owner, Damageable target) {
        target.takeDamage(DAMAGE);
    }
}
