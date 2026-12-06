package logic.character;

import logic.game.GameManager;
import logic.game.Player;

/**
 * Shadow Hunter's hero power: deal 2 damage to the enemy hero.
 * Needs no target, because the enemy hero is always the target.
 */
public class ShadowShotPower extends HeroPower {

    private static final int DAMAGE = 2;

    public ShadowShotPower() {
        super("Shadow Shot", 2, "Deal " + DAMAGE + " damage to the enemy hero.");
    }

    @Override
    protected void activate(GameManager game, Player owner, Damageable target) {
        game.getOpponentOf(owner).getHero().takeDamage(DAMAGE);
    }
}
