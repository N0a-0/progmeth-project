package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.Player;

/** Restores health to a chosen target. */
public class HealEffect implements Effect {

    private final int amount;

    /** @param amount health restored to the chosen target (never above its maximum health) */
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

    /** @return health restored to the chosen target */
    public int getAmount() {
        return amount;
    }
}
