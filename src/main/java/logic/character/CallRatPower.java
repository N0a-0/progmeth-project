package logic.character;

import logic.card.CardLibrary;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

/**
 * Squealer's hero power: summon a 1/1 minion named Rat.
 * It cannot be used while the board is full.
 */
public class CallRatPower extends HeroPower {

    public CallRatPower() {
        super("Call Rat", 2, "Summon a 1/1 Rat.");
    }

    @Override
    public void validate(GameManager game, Player owner) throws InvalidActionException {
        if (!owner.getBoard().hasSpace()) {
            throw new InvalidActionException("Your board is full");
        }
    }

    @Override
    protected void activate(GameManager game, Player owner, Damageable target) {
        owner.getBoard().add(CardLibrary.rat().createMinion(owner));
    }
}
