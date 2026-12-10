package logic.game;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for choosing heroes and decks before the game
 * ({@link GameSetup}, {@link HeroRoster}).
 * <p>
 * Checks that every hero has two legal decks and an existing portrait, that
 * each game gets new card objects, that a deck can only be chosen after its
 * hero, and that the game is built only when both players have chosen.
 */
class GameSetupTest {

    private final HeroDefinition heroA = HeroRoster.getHeroes().get(0);
    private final HeroDefinition heroB = HeroRoster.getHeroes().get(1);

    @Test
    void rosterHasFourHeroesWithTwoDecksEach() {
        assertEquals(4, HeroRoster.getHeroes().size());
        for (HeroDefinition hero : HeroRoster.getHeroes()) {
            assertEquals(2, hero.getDecks().size(), hero.getName());
        }
    }

    @Test
    void everyPremadeDeckFollowsDeckRules() {
        for (HeroDefinition hero : HeroRoster.getHeroes()) {
            for (DeckDefinition deck : hero.getDecks()) {
                // createDeck() throws if the size or copy limit is wrong
                assertEquals(Deck.STANDARD_SIZE, deck.createDeck().size(), deck.getName());
            }
        }
    }

    @Test
    void heroPortraitFilesExist() {
        for (HeroDefinition hero : HeroRoster.getHeroes()) {
            String path = hero.getPortraitPath();
            if (path != null) {
                assertNotNull(getClass().getResource(path), "Missing image: " + path);
                assertEquals(path, hero.createHero().getPortraitPath());
            }
        }
    }

    @Test
    void eachGameGetsNewCardObjects() {
        DeckDefinition deck = heroA.getDecks().get(0);
        assertNotSame(deck.createDeck().draw(), deck.createDeck().draw());
    }

    @Test
    void cannotChooseDeckBeforeHero() {
        GameSetup setup = new GameSetup();
        assertThrows(IllegalStateException.class,
                () -> setup.chooseDeck(0, heroA.getDecks().get(0)));
    }

    @Test
    void cannotChooseDeckOfAnotherHero() {
        GameSetup setup = new GameSetup();
        setup.chooseHero(0, heroA);
        assertThrows(IllegalArgumentException.class,
                () -> setup.chooseDeck(0, heroB.getDecks().get(0)));
    }

    @Test
    void changingHeroClearsDeck() {
        GameSetup setup = new GameSetup();
        setup.chooseHero(0, heroA);
        setup.chooseDeck(0, heroA.getDecks().get(1));
        setup.chooseHero(0, heroB);
        assertNull(setup.getDeck(0));
    }

    @Test
    void createGameNeedsBothPlayers() {
        GameSetup setup = new GameSetup();
        setup.chooseHero(0, heroA);
        setup.chooseDeck(0, heroA.getDecks().get(0));
        assertFalse(setup.isComplete());
        assertThrows(IllegalStateException.class, setup::createGame);
    }

    @Test
    void createGameUsesChosenHeroesAndDecks() {
        GameSetup setup = new GameSetup();
        setup.chooseHero(0, heroA);
        setup.chooseDeck(0, heroA.getDecks().get(0));
        setup.chooseHero(1, heroA); // mirror match is allowed
        setup.chooseDeck(1, heroA.getDecks().get(1));
        assertTrue(setup.isComplete());

        GameManager game = setup.createGame(new Random(1));
        assertEquals("Player 1", game.getPlayer(0).getName());
        assertEquals(heroA.getName(), game.getPlayer(0).getHero().getName());
        assertEquals(heroA.getName(), game.getPlayer(1).getHero().getName());
        assertNotSame(game.getPlayer(0).getHero(), game.getPlayer(1).getHero());
        assertEquals(Deck.STANDARD_SIZE, game.getPlayer(1).getDeck().size());
    }
}
