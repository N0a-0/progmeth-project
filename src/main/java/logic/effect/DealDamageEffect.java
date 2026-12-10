package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.Player;

/** Deals damage to a chosen target. */
public class DealDamageEffect implements Effect {

    private final int amount;

    /** @param amount damage dealt to the chosen target */
    public DealDamageEffect(int amount) {
        this.amount = amount;
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        if (target != null) {
            target.takeDamage(amount);
        }
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }

    /** @return damage dealt to the chosen target */
    public int getAmount() {
        return amount;
    }
}
