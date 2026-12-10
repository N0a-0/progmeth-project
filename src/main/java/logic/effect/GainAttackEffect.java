package logic.effect;

import logic.character.Damageable;
import logic.character.Minion;
import logic.game.GameManager;
import logic.game.Player;

/**
 * Permanently gives attack to a minion. Used by triggered abilities
 * (Spark Adept after a spell, Grave Feaster when a friendly minion dies),
 * where the target is the minion that owns the trigger.
 */
public class GainAttackEffect implements Effect {

    private final int amount;

    /** @param amount attack added to the target minion */
    public GainAttackEffect(int amount) {
        this.amount = amount;
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        if (target instanceof Minion minion) {
            minion.gainAttack(amount);
        }
    }

    /** @return attack added each time the effect is applied */
    public int getAmount() {
        return amount;
    }
}
