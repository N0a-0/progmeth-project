package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.Player;

/** Gives mana for this turn only (used by The Coin). */
public class GainTemporaryManaEffect implements Effect {

    private final int amount;

    /** @param amount mana added for this turn only */
    public GainTemporaryManaEffect(int amount) {
        this.amount = amount;
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        source.getMana().addTemporary(amount);
    }

    /** @return mana added for this turn only */
    public int getAmount() {
        return amount;
    }
}
