package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.Player;

/** Restores health to a chosen target. */
public class HealEffect implements Effect {

    private final int amount;

    public HealEffect(int amount) {
        this.amount = amount;
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        if (target != null) {
            target.heal(amount);
        }
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }

    public int getAmount() {
        return amount;
    }
}
