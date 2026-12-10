package logic.effect;

import logic.card.MinionCard;
import logic.character.Damageable;
import logic.game.Board;
import logic.game.GameManager;
import logic.game.Player;

/**
 * Summons copies of a minion for the source player.
 * Minions that do not fit on the board are not summoned.
 */
public class SummonMinionEffect implements Effect {

    private final MinionCard minionCard;
    private final int count;

    /**
     * @param minionCard card used to create each minion
     * @param count      how many minions to summon; the ones that do not fit on the board are skipped
     */
    public SummonMinionEffect(MinionCard minionCard, int count) {
        this.minionCard = minionCard;
        this.count = count;
    }

    /**
     * Summons a single minion.
     *
     * @param minionCard card used to create the minion
     */
    public SummonMinionEffect(MinionCard minionCard) {
        this(minionCard, 1);
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        Board board = source.getBoard();
        for (int i = 0; i < count && board.hasSpace(); i++) {
            board.add(minionCard.createMinion(source));
        }
    }

    /** @return the card used to create the summoned minions */
    public MinionCard getMinionCard() {
        return minionCard;
    }

    /** @return how many minions this effect tries to summon */
    public int getCount() {
        return count;
    }
}
