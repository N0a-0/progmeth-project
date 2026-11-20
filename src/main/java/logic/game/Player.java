package logic.game;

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

    public String getName() {
        return name;
    }

    public Hero getHero() {
        return hero;
    }

    public Deck getDeck() {
        return deck;
    }

    public Hand getHand() {
        return hand;
    }

    public Board getBoard() {
        return board;
    }

    public Mana getMana() {
        return mana;
    }
}
