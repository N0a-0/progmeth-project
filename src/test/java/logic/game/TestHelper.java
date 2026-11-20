package logic.game;

import logic.card.Card;
import logic.card.CardLibrary;
import logic.character.Hero;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Shared setup code for tests. */
final class TestHelper {

    private TestHelper() {
    }

    /** @return a player with a deck of {@code size} plain 1-mana minions */
    static Player playerWithDeck(String name, int size) {
        List<Card> cards = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            cards.add(CardLibrary.emberImp());
        }
        return new Player(name, new Hero(name + " Hero"), new Deck(cards));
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
