package logic.character;

import logic.game.GameManager;
import logic.game.Player;

/**
 * Shadow Hunter's Blood Offering: sacrifice a friendly minion
 * to gain 1 mana this turn only (like The Coin). It costs no mana,
 * otherwise the mana gained would only pay back its own cost.
 */
public class DarkPactPower extends HeroPower {

    private static final int MANA_GAINED = 1;

    /** Creates Shadow Hunter's power (0 mana): gain 1 mana this turn only. */
    public DarkPactPower() {
        super("Dark Pact", 0,
                "Sacrifice a friendly minion. Gain " + MANA_GAINED + " Mana this turn only.");
    }

    @Override
    protected void activate(GameManager game, Player owner, Minion offering, Damageable target) {
        owner.getMana().addTemporary(MANA_GAINED);
    }
}
