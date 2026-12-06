package logic.effect;

import logic.character.Damageable;
import logic.character.HeroPower;
import logic.game.GameManager;
import logic.game.Player;

/**
 * Lets the source player use their hero power again this turn.
 * The mana cost still has to be paid.
 */
public class RefreshHeroPowerEffect implements Effect {

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        HeroPower power = source.getHero().getHeroPower();
        if (power != null) {
            power.resetForNewTurn();
        }
    }
}
