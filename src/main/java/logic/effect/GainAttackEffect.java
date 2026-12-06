package logic.effect;

import logic.character.Damageable;
import logic.character.Minion;
import logic.game.GameManager;
import logic.game.Player;

/**
 * Permanently gives attack to a minion. Used as an "after you cast a spell"
 * effect, where the target is the minion that owns the effect.
 */
public class GainAttackEffect implements Effect {

    private final int amount;

    public GainAttackEffect(int amount) {
        this.amount = amount;
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        if (target instanceof Minion minion) {
            minion.gainAttack(amount);
        }
    }

    public int getAmount() {
        return amount;
    }
}
