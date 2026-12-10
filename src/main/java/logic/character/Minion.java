package logic.character;

import logic.card.Keyword;
import logic.card.MinionCard;
import logic.card.Trigger;
import logic.card.TriggerType;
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
    private int attack;
    private boolean summoningSick;
    private boolean destroyed;

    /**
     * Creates a minion from its card. It starts with the card's attack and health
     * and with summoning sickness.
     *
     * @param card  the card this minion comes from
     * @param owner the player who controls this minion
     */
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

    /** Permanently raises this minion's attack (e.g. Spark Adept). */
    public void gainAttack(int amount) {
        if (amount > 0) {
            attack += amount;
        }
    }

    /** Destroys this minion directly (e.g. when it is sacrificed). */
    public void destroy() {
        destroyed = true;
    }

    @Override
    public boolean isDead() {
        return destroyed || super.isDead();
    }

    /**
     * @return true if the minion was summoned this turn
     *         (it can still attack if it has {@link Keyword#CHARGE})
     */
    public boolean isSummoningSick() {
        return summoningSick;
    }

    /** @return true if this minion's card has the given keyword */
    public boolean hasKeyword(Keyword keyword) {
        return card.hasKeyword(keyword);
    }

    /** @return the card this minion was created from */
    public MinionCard getCard() {
        return card;
    }

    /** @return the player who controls this minion */
    public Player getOwner() {
        return owner;
    }

    /** @return true if this minion has a Deathrattle */
    public boolean hasDeathrattle() {
        return card.hasDeathrattle();
    }

    /** @return deathrattle effect, or {@code null} if none */
    public Effect getDeathrattle() {
        return card.getDeathrattle();
    }

    /** @return triggered ability, or {@code null} if none */
    public Trigger getTrigger() {
        return card.getTrigger();
    }

    /** @return the effect to apply when {@code type} happens, or {@code null} */
    public Effect getTriggerEffect(TriggerType type) {
        return card.getTriggerEffect(type);
    }

    /** @return end-of-turn effect, or {@code null} if none */
    public Effect getEndOfTurnEffect() {
        return card.getEndOfTurnEffect();
    }
}
