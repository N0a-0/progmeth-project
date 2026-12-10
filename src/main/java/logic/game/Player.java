package logic.game;

import logic.card.Card;
import logic.card.SpellCard;
import logic.character.GameCharacter;
import logic.character.Hero;
import logic.character.Minion;

/**
 * One player: hero, deck, hand, board and mana.
 */
public class Player {

    private final String name;
    private final Hero hero;
    private final Deck deck;
    private final Hand hand = new Hand();
    private final Board board = new Board();
    private final Mana mana = new Mana();
    private boolean lost;
    /** Number of spells this player has cast during the current turn. */
    private int spellsCastThisTurn;

    /**
     * @param name display name, e.g. "Player 1"
     * @param hero the player's hero
     * @param deck the player's deck
     */
    public Player(String name, Hero hero, Deck deck) {
        this.name = name;
        this.hero = hero;
        this.deck = deck;
    }

    /**
     * Draws the top card of the deck.
     * Full hand: the card is burned. Empty deck: the player loses immediately.
     */
    public DrawResult drawCard() {
        if (deck.isEmpty()) {
            lost = true;
            return DrawResult.FATIGUE;
        }
        return hand.add(deck.draw()) ? DrawResult.DRAWN : DrawResult.BURNED;
    }

    /**
     * Draws the top-most spell card from the deck (other cards stay in place).
     * Nothing happens if the deck has no spell; this never causes fatigue.
     *
     * @return the result, or {@code null} if the deck has no spell
     */
    public DrawResult drawSpell() {
        Card spell = deck.drawFirst(card -> card instanceof SpellCard);
        if (spell == null) {
            return null;
        }
        return hand.add(spell) ? DrawResult.DRAWN : DrawResult.BURNED;
    }

    /** Called by the game each time this player casts a spell. */
    public void recordSpellCast() {
        spellsCastThisTurn++;
    }

    /** Resets per-turn counters at the start of this player's turn. */
    public void resetTurnCounters() {
        spellsCastThisTurn = 0;
    }

    /** @return number of spells this player has cast during the current turn */
    public int getSpellsCastThisTurn() {
        return spellsCastThisTurn;
    }

    /** @return true if the character is this player's hero or one of their minions */
    public boolean owns(GameCharacter character) {
        if (character == hero) {
            return true;
        }
        return character instanceof Minion minion && board.contains(minion);
    }

    /** @return true if the player has lost (hero dead or fatigue) */
    public boolean hasLost() {
        return lost || hero.isDead();
    }

    /** @return the player's display name */
    public String getName() {
        return name;
    }

    /** @return the player's hero */
    public Hero getHero() {
        return hero;
    }

    /** @return the player's deck */
    public Deck getDeck() {
        return deck;
    }

    /** @return the player's hand */
    public Hand getHand() {
        return hand;
    }

    /** @return the player's side of the board */
    public Board getBoard() {
        return board;
    }

    /** @return the player's mana */
    public Mana getMana() {
        return mana;
    }
}
