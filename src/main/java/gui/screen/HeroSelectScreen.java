package gui.screen;

import gui.SceneManager;
import gui.component.HeroPortrait;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import logic.character.HeroPower;
import logic.game.GameSetup;
import logic.game.HeroDefinition;
import logic.game.HeroRoster;

/**
 * A player chooses one of the heroes. Next step is {@link DeckSelectScreen}.
 */
public class HeroSelectScreen extends SelectionScreen<HeroDefinition> {

    private static final double PORTRAIT_SIZE = 150;

    private final GameSetup setup;
    private final int playerIndex;

    /**
     * @param showHandoverCover true to cover the screen until the player is ready
     *                          (used when the computer is passed to Player 2)
     */
    public HeroSelectScreen(GameSetup setup, int playerIndex, boolean showHandoverCover) {
        super("hero-select", HeroRoster.getHeroes(), setup.getHero(playerIndex));
        this.setup = setup;
        this.playerIndex = playerIndex;
        init();
        if (showHandoverCover) {
            showCover(setup.getPlayerName(playerIndex) + ", choose your hero", "I'm ready", null);
        }
    }

    @Override
    protected String getTitleText() {
        return setup.getPlayerName(playerIndex) + " - Choose Your Hero";
    }

    @Override
    protected String getHintText() {
        return "Click a hero, then press Confirm (or double click).";
    }

    @Override
    protected Node buildOptionView(HeroDefinition hero) {
        HeroPower power = hero.previewHeroPower();
        String powerText = (power == null) ? "No hero power"
                : "Hero Power: " + power.getName() + " (" + power.getManaCost() + " mana)\n"
                + power.getDescription();

        VBox box = new VBox(10,
                new HeroPortrait(hero.getPortraitPath(), hero.getName(), PORTRAIT_SIZE),
                styledLabel(hero.getName(), "choice-title"),
                styledLabel(hero.getDescription(), "choice-text"),
                styledLabel(powerText, "choice-power"),
                styledLabel(hero.getDecks().size() + " decks", "choice-text"));
        box.setAlignment(Pos.TOP_CENTER);
        return box;
    }

    @Override
    protected void onConfirm(HeroDefinition hero) {
        setup.chooseHero(playerIndex, hero);
        SceneManager.showDeckSelect(setup, playerIndex);
    }

    @Override
    protected void onBack() {
        if (playerIndex == 0) {
            SceneManager.showMainMenu();
        } else {
            // Go back to the previous player's deck choice.
            SceneManager.showDeckSelect(setup, playerIndex - 1);
        }
    }
}
