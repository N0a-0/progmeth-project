package logic.character;

import logic.game.GameManager;
import logic.game.Player;

/**
 * Example hero power: gain armor. Placeholder until the real hero powers are designed.
 */
public class ArmorUpPower extends HeroPower {

    private final int armorAmount;

    public ArmorUpPower() {
        super("Armor Up", 2);
        this.armorAmount = 2;
    }

    @Override
    protected void activate(GameManager game, Player owner, Damageable target) {
        owner.getHero().gainArmor(armorAmount);
    }
}
