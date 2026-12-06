package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.Player;

/**
 * The source player draws the top-most spell from their deck.
 * Does nothing if the deck has no spell left.
 */
public class DrawSpellEffect implements Effect {

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        source.drawSpell();
    }
}
