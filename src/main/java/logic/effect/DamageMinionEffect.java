package logic.effect;

import logic.card.Keyword;
import logic.character.Damageable;
import logic.character.Minion;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

/**
 * Deals damage to a chosen minion (heroes cannot be chosen).
 * A minion with Taunt can take a different amount (used by Piercing Shot).
 */
public class DamageMinionEffect implements Effect {

    private final int amount;
    private final int amountVsTaunt;

    /**
     * @param amount        damage dealt to a minion without Taunt
     * @param amountVsTaunt damage dealt to a minion with Taunt
     */
    public DamageMinionEffect(int amount, int amountVsTaunt) {
        this.amount = amount;
        this.amountVsTaunt = amountVsTaunt;
    }

    /**
     * Deals the same damage whether or not the minion has Taunt.
     *
     * @param amount damage dealt to the chosen minion
     */
    public DamageMinionEffect(int amount) {
        this(amount, amount);
    }

    @Override
    public void validateTarget(GameManager game, Player source, Damageable target)
            throws InvalidActionException {
        if (!(target instanceof Minion)) {
            throw new InvalidActionException("Choose a minion");
        }
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        if (target instanceof Minion minion) {
            minion.takeDamage(minion.hasKeyword(Keyword.TAUNT) ? amountVsTaunt : amount);
        }
    }

    @Override
    public boolean requiresTarget() {
        return true;
    }

    /** @return damage dealt to a minion without Taunt */
    public int getAmount() {
        return amount;
    }

    /** @return damage dealt to a minion with Taunt */
    public int getAmountVsTaunt() {
        return amountVsTaunt;
    }
}
