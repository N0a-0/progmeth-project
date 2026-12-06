package logic.effect;

import logic.card.Card;
import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.Player;

import java.util.function.Supplier;

/**
 * Adds a new card to the source player's hand.
 * If the hand is full, the card is burned like an overdraw.
 */
public class AddCardToHandEffect implements Effect {

    private final Supplier<? extends Card> cardMaker;

    /** @param cardMaker creates a new card object each time the effect is applied */
    public AddCardToHandEffect(Supplier<? extends Card> cardMaker) {
        this.cardMaker = cardMaker;
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        source.getHand().add(cardMaker.get());
    }
}
