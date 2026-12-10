package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.Player;

/** The source player's hero gains armor. */
public class GainArmorEffect implements Effect {

    private final int amount;

    /** @param amount armor gained by the source player's hero */
    public GainArmorEffect(int amount) {
        this.amount = amount;
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        source.getHero().gainArmor(amount);
    }

    /** @return armor gained by the source player's hero */
    public int getAmount() {
        return amount;
    }
}
