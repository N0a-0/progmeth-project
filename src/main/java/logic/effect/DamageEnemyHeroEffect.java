package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.Player;

/** Deals damage to the enemy hero. Needs no target (useful for deathrattles). */
public class DamageEnemyHeroEffect implements Effect {

    private final int amount;

    /** @param amount damage dealt to the enemy hero */
    public DamageEnemyHeroEffect(int amount) {
        this.amount = amount;
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        game.getOpponentOf(source).getHero().takeDamage(amount);
    }

    /** @return damage dealt to the enemy hero */
    public int getAmount() {
        return amount;
    }
}
