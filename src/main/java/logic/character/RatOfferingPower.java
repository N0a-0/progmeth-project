package logic.character;

import logic.card.CardLibrary;
import logic.game.GameManager;
import logic.game.Player;

/**
 * Squealer's Blood Offering: sacrifice a friendly minion, summon a 1/1 Rat
 * in the freed slot and draw a card. If a Deathrattle filled the board,
 * the Rat is not summoned (the card is still drawn).
 */
public class RatOfferingPower extends HeroPower {

    /** Creates Squealer's power (1 mana): summon a 1/1 Rat and draw a card. */
    public RatOfferingPower() {
        super("Rat Offering", 1, "Sacrifice a friendly minion. Summon a 1/1 Rat and draw a card.");
    }

    @Override
    protected void activate(GameManager game, Player owner, Minion offering, Damageable target) {
        if (owner.getBoard().hasSpace()) {
            owner.getBoard().add(CardLibrary.rat().createMinion(owner));
        }
        owner.drawCard();
    }
}
