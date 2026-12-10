package logic.game;

import java.util.Random;

/**
 * Pre-game choices of both players: which hero and which deck.
 * Order of the screens: Player 1 hero -> Player 1 deck -> Player 2 hero
 * -> Player 2 deck -> mulligan. Player 1 always goes first.
 */
public class GameSetup {

    /** Number of players in one game. */
    public static final int PLAYER_COUNT = 2;

    private final String[] playerNames = {"Player 1", "Player 2"};
    private final HeroDefinition[] heroes = new HeroDefinition[PLAYER_COUNT];
    private final DeckDefinition[] decks = new DeckDefinition[PLAYER_COUNT];

    /** Chooses a hero. Changing to a different hero clears the chosen deck. */
    public void chooseHero(int playerIndex, HeroDefinition hero) {
        checkIndex(playerIndex);
        if (hero == null) {
            throw new IllegalArgumentException("Hero must not be null");
        }
        if (heroes[playerIndex] != hero) {
            decks[playerIndex] = null;
        }
        heroes[playerIndex] = hero;
    }

    /**
     * Chooses a deck of the player's hero.
     *
     * @throws IllegalStateException    if the player has not chosen a hero yet
     * @throws IllegalArgumentException if the deck does not belong to that hero
     */
    public void chooseDeck(int playerIndex, DeckDefinition deck) {
        checkIndex(playerIndex);
        HeroDefinition hero = heroes[playerIndex];
        if (hero == null) {
            throw new IllegalStateException("Choose a hero before choosing a deck");
        }
        if (!hero.hasDeck(deck)) {
            throw new IllegalArgumentException(deck + " is not a deck of " + hero.getName());
        }
        decks[playerIndex] = deck;
    }

    /** @return true when both players have chosen a hero and a deck */
    public boolean isComplete() {
        for (int i = 0; i < PLAYER_COUNT; i++) {
            if (heroes[i] == null || decks[i] == null) {
                return false;
            }
        }
        return true;
    }

    /** Builds the players and a new (not yet started) game. */
    public GameManager createGame(Random random) {
        if (!isComplete()) {
            throw new IllegalStateException("Both players must choose a hero and a deck");
        }
        Player first = createPlayer(0);
        Player second = createPlayer(1);
        return new GameManager(first, second, random);
    }

    /**
     * Builds the players and a new (not yet started) game that shuffles with a new random source.
     *
     * @return the new game
     * @throws IllegalStateException if a player has not chosen a hero and a deck
     */
    public GameManager createGame() {
        return createGame(new Random());
    }

    private Player createPlayer(int index) {
        return new Player(playerNames[index], heroes[index].createHero(), decks[index].createDeck());
    }

    private void checkIndex(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COUNT) {
            throw new IllegalArgumentException("Invalid player index: " + playerIndex);
        }
    }

    /** @return the player's display name, e.g. "Player 1" */
    public String getPlayerName(int playerIndex) {
        checkIndex(playerIndex);
        return playerNames[playerIndex];
    }

    /** @return the chosen hero, or {@code null} if not chosen yet */
    public HeroDefinition getHero(int playerIndex) {
        checkIndex(playerIndex);
        return heroes[playerIndex];
    }

    /** @return the chosen deck, or {@code null} if not chosen yet */
    public DeckDefinition getDeck(int playerIndex) {
        checkIndex(playerIndex);
        return decks[playerIndex];
    }
}
