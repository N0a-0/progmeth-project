package logic.character;

import logic.game.GameManager;
import logic.game.Player;

/**
 * Iron Knight's Blood Offering: sacrifice a friendly minion
 * and gain armor equal to its health.
 */
public class BloodBulwarkPower extends HeroPower {

    /** Creates Iron Knight's power (1 mana): gain armor equal to the sacrificed minion's health. */
    public BloodBulwarkPower() {
        super("Blood Bulwark", 1, "Sacrifice a friendly minion. Gain Armor equal to its Health.");
    }

    @Override
    protected void activate(GameManager game, Player owner, Minion offering, Damageable target) {
        owner.getHero().gainArmor(offering.getHealth());
    }
}
