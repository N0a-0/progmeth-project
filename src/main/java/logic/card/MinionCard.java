package logic.card;

import logic.character.Damageable;
import logic.character.Minion;
import logic.effect.Effect;
import logic.game.Board;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * A card that summons a minion to the board.
 * A minion card may have a blood cost: the player must sacrifice that many
 * of their own minions (in addition to paying mana) to play it.
 * <p>
 * A minion may also have:
 * <ul>
 *   <li>a Battlecry: triggers only when the card is played from the hand
 *       (not when the minion is summoned by another effect);</li>
 *   <li>a Deathrattle: triggers when the minion dies (including when it is sacrificed).</li>
 * </ul>
 */
public class MinionCard extends Card {

    private final int attack;
    private final int health;
    private final int bloodCost;
    private final EnumSet<Keyword> keywords;
    private final Effect battlecry;
    private final Effect deathrattle;
    private final Effect endOfTurnEffect;
    private final Trigger trigger;

    /**
     * @param trigger ability that reacts to an event while this minion is on the board,
     *                or {@code null} for none
     */
    public MinionCard(String name, int manaCost, Rarity rarity, String description,
                      int attack, int health, int bloodCost, Set<Keyword> keywords,
                      Effect battlecry, Effect deathrattle, Effect endOfTurnEffect,
                      Trigger trigger) {
        super(name, manaCost, rarity, description);
        if (attack < 0 || health <= 0) {
            throw new IllegalArgumentException("Attack must be >= 0 and health must be > 0");
        }
        if (bloodCost < 0 || bloodCost > Board.MAX_SIZE) {
            throw new IllegalArgumentException("Blood cost must be between 0 and " + Board.MAX_SIZE);
        }
        this.attack = attack;
        this.health = health;
        this.bloodCost = bloodCost;
        this.keywords = (keywords == null || keywords.isEmpty())
                ? EnumSet.noneOf(Keyword.class) : EnumSet.copyOf(keywords);
        this.battlecry = battlecry;
        this.deathrattle = deathrattle;
        this.endOfTurnEffect = endOfTurnEffect;
        this.trigger = trigger;
    }

    /** Constructor for a minion without a triggered ability. */
    public MinionCard(String name, int manaCost, Rarity rarity, String description,
                      int attack, int health, int bloodCost, Set<Keyword> keywords,
                      Effect battlecry, Effect deathrattle, Effect endOfTurnEffect) {
        this(name, manaCost, rarity, description, attack, health, bloodCost, keywords,
                battlecry, deathrattle, endOfTurnEffect, null);
    }

    /** Convenience constructor for a plain minion without special effects. */
    public MinionCard(String name, int manaCost, Rarity rarity, int attack, int health) {
        this(name, manaCost, rarity, "", attack, health, 0, null, null, null, null);
    }

    @Override
    public void validate(GameManager game, Player owner, PlayContext context)
            throws InvalidActionException {
        if (context.sacrifices().size() != bloodCost) {
            throw new InvalidActionException(
                    "This minion needs exactly " + bloodCost + " sacrifice(s)");
        }
        if (new HashSet<>(context.sacrifices()).size() != context.sacrifices().size()) {
            throw new InvalidActionException("The same minion cannot be sacrificed twice");
        }
        for (Minion sacrifice : context.sacrifices()) {
            if (!owner.getBoard().contains(sacrifice)) {
                throw new InvalidActionException("You can only sacrifice your own minions on the board");
            }
        }
        // Sacrificed minions leave the board first, so their slots can be reused.
        if (owner.getBoard().size() - bloodCost >= Board.MAX_SIZE) {
            throw new InvalidActionException("Your board is full");
        }
        if (battlecryRequiresTarget()) {
            validateBattlecryTarget(game, owner, context);
        }
    }

    private void validateBattlecryTarget(GameManager game, Player owner, PlayContext context)
            throws InvalidActionException {
        Damageable target = context.target();
        if (target == null) {
            throw new InvalidActionException("Choose a target for the Battlecry");
        }
        if (target.isDead()) {
            throw new InvalidActionException("The target is already dead");
        }
        if (target instanceof Minion minion && context.sacrifices().contains(minion)) {
            throw new InvalidActionException("You cannot target a minion you are sacrificing");
        }
        battlecry.validateTarget(game, owner, target);
    }

    @Override
    public void play(GameManager game, Player owner, PlayContext context) {
        Board board = owner.getBoard();
        // Keep one slot for the new minion so deathrattle summons cannot take it.
        board.reserveSlot();
        try {
            for (Minion sacrifice : context.sacrifices()) {
                sacrifice.destroy();
            }
            // Sacrificed minions count as dead: their deathrattles resolve first.
            game.processDeaths();
        } finally {
            board.releaseReservation();
        }
        board.add(createMinion(owner));

        // Battlecry happens after the minion is on the board. Deaths it causes
        // are resolved by GameManager right after this method returns.
        if (battlecry != null) {
            Damageable target = battlecryRequiresTarget() ? context.target() : null;
            battlecry.apply(game, owner, target);
        }
    }

    /** @return a new minion instance based on this card */
    public Minion createMinion(Player owner) {
        return new Minion(this, owner);
    }

    @Override
    public MinionCard copy() {
        return new MinionCard(getName(), getManaCost(), getRarity(), getDescription(),
                attack, health, bloodCost, keywords, battlecry, deathrattle, endOfTurnEffect,
                trigger);
    }

    /** @return attack of the minion this card summons */
    public int getAttack() {
        return attack;
    }

    /** @return starting health of the minion this card summons */
    public int getHealth() {
        return health;
    }

    /** @return number of own minions that must be sacrificed to play this card (0 for none) */
    public int getBloodCost() {
        return bloodCost;
    }

    /**
     * Checks only the number of minions, so the GUI can refuse a blood-cost card
     * before asking the player to choose sacrifices. Full validation is still
     * done by {@link #validate} when the card is played.
     *
     * @return true if {@code owner} has at least as many minions on the board as the blood cost
     */
    public boolean hasEnoughSacrifices(Player owner) {
        return owner.getBoard().size() >= bloodCost;
    }

    /** @return true if the minion has the given keyword */
    public boolean hasKeyword(Keyword keyword) {
        return keywords.contains(keyword);
    }

    /** @return a copy of the minion's keywords */
    public Set<Keyword> getKeywords() {
        return EnumSet.copyOf(keywords);
    }

    /** @return battlecry effect, or {@code null} if this minion has none */
    public Effect getBattlecry() {
        return battlecry;
    }

    /** @return true if this card has a Battlecry */
    public boolean hasBattlecry() {
        return battlecry != null;
    }

    /** @return true if the player must choose a target for the battlecry */
    public boolean battlecryRequiresTarget() {
        return battlecry != null && battlecry.requiresTarget();
    }

    /** @return true if this card has a Deathrattle */
    public boolean hasDeathrattle() {
        return deathrattle != null;
    }

    /** @return deathrattle effect, or {@code null} if this minion has none */
    public Effect getDeathrattle() {
        return deathrattle;
    }

    /** @return end-of-turn effect, or {@code null} if this minion has none */
    public Effect getEndOfTurnEffect() {
        return endOfTurnEffect;
    }

    /** @return triggered ability, or {@code null} if this minion has none */
    public Trigger getTrigger() {
        return trigger;
    }

    /** @return the trigger's effect if it reacts to {@code type}, otherwise {@code null} */
    public Effect getTriggerEffect(TriggerType type) {
        return (trigger != null && trigger.type() == type) ? trigger.effect() : null;
    }
}
