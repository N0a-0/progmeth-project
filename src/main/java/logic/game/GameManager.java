package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;
import logic.card.Keyword;
import logic.card.PlayContext;
import logic.card.TriggerType;
import logic.character.Damageable;
import logic.character.GameCharacter;
import logic.character.HeroPower;
import logic.character.Minion;
import logic.effect.Effect;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Controls the flow of one game between two players on the same computer:
 * mulligan, turns, playing cards, attacking, deaths and the win condition.
 * The GUI only calls methods of this class and reads the game state.
 */
public class GameManager {

    /** Current stage of the game: MULLIGAN (choosing starting cards), PLAYING or GAME_OVER. */
    public enum Phase { MULLIGAN, PLAYING, GAME_OVER }

    /** Number of cards in the first player's starting hand. */
    public static final int FIRST_PLAYER_START_CARDS = 3;
    /** Number of cards in the second player's starting hand (The Coin is added after the mulligan). */
    public static final int SECOND_PLAYER_START_CARDS = 4;

    private final Player[] players;
    private final Random random;
    private final boolean[] mulliganDone = new boolean[2];
    private int currentIndex;
    private int turnNumber;
    private Phase phase;
    private Player winner;

    /**
     * @param first  player who goes first
     * @param second player who goes second (receives The Coin)
     * @param random random source for shuffling (pass a seeded Random in tests)
     */
    public GameManager(Player first, Player second, Random random) {
        this.players = new Player[]{first, second};
        this.random = random;
    }

    /**
     * Creates a game that shuffles with a new random source.
     *
     * @param first  player who goes first
     * @param second player who goes second (receives The Coin)
     */
    public GameManager(Player first, Player second) {
        this(first, second, new Random());
    }

    // ------------------------------------------------------------------
    // Game start
    // ------------------------------------------------------------------

    /** Shuffles both decks and draws the starting hands. */
    public void startGame() {
        for (Player player : players) {
            player.getDeck().shuffle(random);
        }
        drawCards(players[0], FIRST_PLAYER_START_CARDS);
        drawCards(players[1], SECOND_PLAYER_START_CARDS);
        currentIndex = 0;
        turnNumber = 0;
        phase = Phase.MULLIGAN;
    }

    /**
     * Replaces the chosen cards with new ones from the deck (once per player).
     * New cards are drawn first, then the replaced cards are shuffled back,
     * so a player never redraws the same card.
     * When both players are done, the first turn starts.
     */
    public void mulligan(Player player, List<Card> toReplace) throws InvalidActionException {
        if (phase != Phase.MULLIGAN) {
            throw new InvalidActionException("Mulligan is over");
        }
        int index = indexOf(player);
        if (mulliganDone[index]) {
            throw new InvalidActionException("You have already done your mulligan");
        }
        List<Card> returned = new ArrayList<>();
        for (Card card : toReplace) {
            if (player.getHand().remove(card)) {
                returned.add(card);
            }
        }
        drawCards(player, returned.size());
        player.getDeck().returnAndShuffle(returned, random);
        mulliganDone[index] = true;

        if (mulliganDone[0] && mulliganDone[1]) {
            players[1].getHand().add(CardLibrary.theCoin());
            phase = Phase.PLAYING;
            startTurn();
        }
    }

    // ------------------------------------------------------------------
    // Turn structure
    // ------------------------------------------------------------------

    /** Start of turn: +1 crystal, refill mana, reset characters, draw 1 card. */
    private void startTurn() {
        Player current = getCurrentPlayer();
        turnNumber++;
        current.getMana().gainCrystal();
        current.getMana().refill();
        current.resetTurnCounters();
        current.getHero().resetForNewTurn();
        for (Minion minion : current.getBoard().getMinions()) {
            minion.resetForNewTurn();
        }
        current.drawCard();
        checkGameOver();
    }

    /** End of turn: trigger end-of-turn effects, then pass the turn. */
    public void endTurn() throws InvalidActionException {
        requirePlaying();
        Player current = getCurrentPlayer();
        // Copy the list because effects may change the board.
        for (Minion minion : new ArrayList<>(current.getBoard().getMinions())) {
            Effect effect = minion.getEndOfTurnEffect();
            if (effect != null && !minion.isDead()) {
                effect.apply(this, current, null);
            }
        }
        processDeaths();
        checkGameOver();
        if (phase == Phase.GAME_OVER) {
            return;
        }
        currentIndex = 1 - currentIndex;
        startTurn();
    }

    // ------------------------------------------------------------------
    // Player actions
    // ------------------------------------------------------------------

    /**
     * Plays a card from the current player's hand.
     *
     * @throws InvalidActionException if the card cannot be played
     */
    public void playCard(Card card, PlayContext context) throws InvalidActionException {
        requirePlaying();
        Player current = getCurrentPlayer();
        PlayContext safeContext = (context == null) ? PlayContext.none() : context;
        if (!current.getHand().contains(card)) {
            throw new InvalidActionException("That card is not in your hand");
        }
        if (!current.getMana().canAfford(card.getManaCost())) {
            throw new InvalidActionException("Not enough mana");
        }
        card.validate(this, current, safeContext);

        current.getMana().spend(card.getManaCost());
        current.getHand().remove(card);
        card.play(this, current, safeContext);
        processDeaths();
        checkGameOver();
    }

    /**
     * Makes one of the current player's characters attack an enemy character.
     * Both sides deal damage at the same time. A defending hero deals no damage back.
     */
    public void attack(GameCharacter attacker, GameCharacter defender) throws InvalidActionException {
        requirePlaying();
        Player current = getCurrentPlayer();
        Player opponent = getOpponentOf(current);
        if (!current.owns(attacker)) {
            throw new InvalidActionException("You can only attack with your own characters");
        }
        if (!opponent.owns(defender)) {
            throw new InvalidActionException("You can only attack enemy characters");
        }
        if (isBlockedByTaunt(defender)) {
            throw new InvalidActionException("A minion with Taunt is in the way");
        }
        if (!attacker.canAttack()) {
            throw new InvalidActionException(attacker.getName() + " cannot attack now");
        }

        // Read before attacking: the weapon may break during the attack.
        Effect afterAttack = attacker.getAfterAttackEffect();
        int attackerDamage = attacker.getAttack();
        int defenderDamage = (defender instanceof Minion) ? defender.getAttack() : 0;
        defender.takeDamage(attackerDamage);
        attacker.takeDamage(defenderDamage);
        attacker.onAttackPerformed();
        if (afterAttack != null && !current.hasLost()) {
            afterAttack.apply(this, current, null);
        }

        processDeaths();
        checkGameOver();
    }

    /**
     * Uses the current player's hero power (a Blood Offering).
     *
     * @param offering one of the current player's minions, sacrificed to pay for the power
     * @param target   the chosen target, or {@code null} if the power needs none
     * @throws InvalidActionException if the power cannot be used with these choices
     */
    public void useHeroPower(Minion offering, Damageable target) throws InvalidActionException {
        requirePlaying();
        Player current = getCurrentPlayer();
        HeroPower power = current.getHero().getHeroPower();
        if (power == null) {
            throw new InvalidActionException("Your hero has no hero power");
        }
        if (power.isUsedThisTurn()) {
            throw new InvalidActionException("Hero power already used this turn");
        }
        if (!current.getMana().canAfford(power.getManaCost())) {
            throw new InvalidActionException("Not enough mana");
        }
        power.validate(this, current, offering, target);
        current.getMana().spend(power.getManaCost());
        power.use(this, current, offering, target);
        processDeaths();
        checkGameOver();
    }

    /** The current player gives up, so the opponent wins immediately. */
    public void surrender() throws InvalidActionException {
        requirePlaying();
        winner = getOpponentOf(getCurrentPlayer());
        phase = Phase.GAME_OVER;
    }

    // ------------------------------------------------------------------
    // Rules helpers
    // ------------------------------------------------------------------

    /**
     * Called by a spell after its effect resolves: counts the spell and triggers
     * "after you cast a spell" effects of the caster's living minions.
     */
    public void onSpellCast(Player caster) {
        caster.recordSpellCast();
        fireTriggers(caster, TriggerType.AFTER_FRIENDLY_SPELL);
    }

    /** Applies the matching triggered abilities of the owner's living minions. */
    private void fireTriggers(Player owner, TriggerType type) {
        // Copy the list because effects may change the board.
        for (Minion minion : new ArrayList<>(owner.getBoard().getMinions())) {
            Effect effect = minion.getTriggerEffect(type);
            if (effect != null && !minion.isDead()) {
                effect.apply(this, owner, minion);
            }
        }
    }

    /**
     * Taunt rule: while a side has a living Taunt minion, attacks against that side
     * must target a Taunt minion. Spells and hero powers are not affected.
     *
     * @return true if {@code defender} cannot be attacked because of Taunt
     */
    public boolean isBlockedByTaunt(GameCharacter defender) {
        for (Player owner : players) {
            if (owner.owns(defender)) {
                boolean defenderHasTaunt = defender instanceof Minion minion
                        && minion.hasKeyword(Keyword.TAUNT);
                return !defenderHasTaunt && owner.getBoard().hasTaunt();
            }
        }
        return false;
    }

    /**
     * Removes dead minions from both boards and resolves their deathrattles.
     * Repeats until nothing else dies (a deathrattle may kill more minions).
     */
    public void processDeaths() {
        boolean someoneDied = true;
        while (someoneDied) {
            someoneDied = false;
            for (Player player : orderedFromCurrent()) {
                for (Minion dead : player.getBoard().removeDeadMinions()) {
                    someoneDied = true;
                    Effect deathrattle = dead.getDeathrattle();
                    if (deathrattle != null) {
                        deathrattle.apply(this, dead.getOwner(), null);
                    }
                    fireTriggers(dead.getOwner(), TriggerType.FRIENDLY_MINION_DIES);
                }
            }
        }
    }

    /** Ends the game if a player has lost. Both losing at once is a draw. */
    private void checkGameOver() {
        boolean firstLost = players[0].hasLost();
        boolean secondLost = players[1].hasLost();
        if (!firstLost && !secondLost) {
            return;
        }
        phase = Phase.GAME_OVER;
        if (firstLost && !secondLost) {
            winner = players[1];
        } else if (secondLost && !firstLost) {
            winner = players[0];
        } else {
            winner = null;
        }
    }

    private void drawCards(Player player, int count) {
        for (int i = 0; i < count; i++) {
            player.drawCard();
        }
    }

    private void requirePlaying() throws InvalidActionException {
        if (phase != Phase.PLAYING) {
            throw new InvalidActionException("The game is not in progress");
        }
    }

    private int indexOf(Player player) {
        if (player == players[0]) {
            return 0;
        }
        if (player == players[1]) {
            return 1;
        }
        throw new IllegalArgumentException("Player is not in this game");
    }

    /** @return both players, current player first (used for death order) */
    private Player[] orderedFromCurrent() {
        return new Player[]{players[currentIndex], players[1 - currentIndex]};
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    /** @return the player whose turn it is */
    public Player getCurrentPlayer() {
        return players[currentIndex];
    }

    /**
     * @return the other player of this game
     * @throws IllegalArgumentException if {@code player} is not in this game
     */
    public Player getOpponentOf(Player player) {
        return players[1 - indexOf(player)];
    }

    /**
     * @param index 0 for the first player, 1 for the second player
     * @return that player
     */
    public Player getPlayer(int index) {
        return players[index];
    }

    /** @return the current stage of the game */
    public Phase getPhase() {
        return phase;
    }

    /**
     * @return number of turns started so far, counting the turns of both players
     *         (0 during the mulligan)
     */
    public int getTurnNumber() {
        return turnNumber;
    }

    /** @return true if the player has finished their mulligan */
    public boolean isMulliganDone(Player player) {
        return mulliganDone[indexOf(player)];
    }

    /** @return the winner, or {@code null} if the game is not over or is a draw */
    public Player getWinner() {
        return winner;
    }

    /** @return true once the game has ended */
    public boolean isGameOver() {
        return phase == Phase.GAME_OVER;
    }
}
