package logic.character;

import logic.card.Keyword;
import logic.card.MinionCard;
import logic.effect.Effect;
import logic.game.Player;

/**
 * A minion on the board, created from a {@link MinionCard}.
 * A newly summoned minion has summoning sickness and cannot attack
 * this turn unless it has {@link Keyword#CHARGE}.
 */
public class Minion extends GameCharacter {

    private final MinionCard card;
    private final Player owner;
    private final int attack;
    private boolean summoningSick;
    private boolean destroyed;

    public Minion(MinionCard card, Player owner) {
        super(card.getName(), card.getHealth());
        this.card = card;
        this.owner = owner;
        this.attack = card.getAttack();
        this.summoningSick = true;
    }

    @Override
    public int getAttack() {
        return attack;
    }

    @Override
    protected boolean isReadyToAttack() {
        return !summoningSick || card.hasKeyword(Keyword.CHARGE);
    }

    /** Summoning sickness wears off at the start of the owner's next turn. */
    @Override
    public void resetForNewTurn() {
        super.resetForNewTurn();
        summoningSick = false;
    }

    /** Destroys this minion directly (e.g. when it is sacrificed). */
    public void destroy() {
        destroyed = true;
    }

    @Override
    public boolean isDead() {
        return destroyed || super.isDead();
    }

    public boolean isSummoningSick() {
        return summoningSick;
    }

    public boolean hasKeyword(Keyword keyword) {
        return card.hasKeyword(keyword);
    }

    public MinionCard getCard() {
        return card;
    }

    public Player getOwner() {
        return owner;
    }

    public boolean hasDeathrattle() {
        return card.hasDeathrattle();
    }

    /** @return deathrattle effect, or {@code null} if none */
    public Effect getDeathrattle() {
        return card.getDeathrattle();
    }

    /** @return end-of-turn effect, or {@code null} if none */
    public Effect getEndOfTurnEffect() {
        return card.getEndOfTurnEffect();
    }
}
