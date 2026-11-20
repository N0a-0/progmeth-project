package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.Player;

/** The source player draws cards. */
public class DrawCardsEffect implements Effect {

    private final int count;

    public DrawCardsEffect(int count) {
        this.count = count;
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        for (int i = 0; i < count && !source.hasLost(); i++) {
            source.drawCard();
        }
    }

    public int getCount() {
        return count;
    }
}
