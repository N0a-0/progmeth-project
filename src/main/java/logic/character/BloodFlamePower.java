package logic.character;

import logic.game.GameManager;
import logic.game.Player;

/**
 * Flame Mage's Blood Offering: sacrifice a friendly minion and deal damage
 * equal to its attack to a target chosen by the player (any hero or minion).
 */
public class BloodFlamePower extends HeroPower {

    /** Creates Flame Mage's power (1 mana): deal damage equal to the sacrificed minion's attack to a target. */
    public BloodFlamePower() {
        super("Blood Flame", 1,
                "Sacrifice a friendly minion. Deal damage equal to its Attack to a target.");
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }

    @Override
    protected void activate(GameManager game, Player owner, Minion offering, Damageable target) {
        target.takeDamage(offering.getAttack());
    }
}
