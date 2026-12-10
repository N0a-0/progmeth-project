package logic.effect;

import logic.character.Damageable;
import logic.character.Minion;
import logic.game.GameManager;
import logic.game.Player;

import java.util.ArrayList;

/** Deals damage to every minion on the enemy side of the board. */
public class DamageAllEnemyMinionsEffect implements Effect {

    private final int amount;

    /** @param amount damage dealt to each enemy minion */
    public DamageAllEnemyMinionsEffect(int amount) {
        this.amount = amount;
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        Player enemy = game.getOpponentOf(source);
        // Copy the list; dead minions are removed later by GameManager.
        for (Minion minion : new ArrayList<>(enemy.getBoard().getMinions())) {
            minion.takeDamage(amount);
        }
    }

    /** @return damage dealt to each enemy minion */
    public int getAmount() {
        return amount;
    }
}
