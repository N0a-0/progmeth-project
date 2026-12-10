package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;
import logic.character.Hero;
import logic.character.HeroPower;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Shared setup code for tests. */
final class TestHelper {

    private TestHelper() {
    }

    /** @return a player with a deck of {@code size} 1-mana minions and no hero power */
    static Player playerWithDeck(String name, int size) {
        return playerWithDeck(name, size, null);
    }

    /**
     * @param power the hero power given to the player's hero, or {@code null} for none
     * @return a player with a deck of {@code size} 1-mana minions and the given hero power
     */
    static Player playerWithDeck(String name, int size, HeroPower power) {
        List<Card> cards = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            cards.add(CardLibrary.emberImp());
        }
        return new Player(name, new Hero(name + " Hero", power), new Deck(cards));
    }

    /** @return a started game where both players skipped the mulligan */
    static GameManager startedGame(Player first, Player second) throws InvalidActionException {
        GameManager game = new GameManager(first, second, new Random(42));
        game.startGame();
        game.mulligan(first, List.of());
        game.mulligan(second, List.of());
        return game;
    }

    /** Gives the current player enough mana for testing. */
    static void giveMana(Player player, int amount) {
        player.getMana().addTemporary(amount);
    }
}
