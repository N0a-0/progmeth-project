package logic.character;

import logic.game.GameManager;
import logic.game.Player;

/**
 * Iron Knight's hero power: gain 2 armor.
 */
public class ArmorUpPower extends HeroPower {

    private static final int ARMOR_AMOUNT = 2;

    public ArmorUpPower() {
        super("Armor Up", 2, "Gain " + ARMOR_AMOUNT + " armor.");
    }

    @Override
    protected void activate(GameManager game, Player owner, Damageable target) {
        owner.getHero().gainArmor(ARMOR_AMOUNT);
    }
}
