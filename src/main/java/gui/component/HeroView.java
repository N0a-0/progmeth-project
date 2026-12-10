package gui.component;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import logic.character.Hero;
import logic.character.Weapon;

/**
 * A hero on the board: portrait on the left, name and weapon next to it.
 * The bottom-right corner shows the armor (shield badge, only when > 0)
 * stacked above the current health (red badge).
 */
public class HeroView extends CharacterView<Hero> {

    /** Width of the hero view in pixels. */
    public static final double WIDTH = 210;
    /** Height of the hero view in pixels. */
    public static final double HEIGHT = 120;
    private static final double PORTRAIT_SIZE = 96;

    private final Label name = new Label();
    private final Label health = new Label();
    private final Label armor = new Label();
    private final Label weapon = new Label();

    /**
     * Builds the view and fills it with the hero's current values.
     *
     * @param hero the hero to show
     */
    public HeroView(Hero hero) {
        super(hero, "hero");
        CardView.fixSize(this, WIDTH, HEIGHT);

        name.getStyleClass().add("hero-name");
        health.getStyleClass().add("hero-health-badge");
        armor.getStyleClass().add("hero-armor-badge");
        weapon.getStyleClass().add("hero-weapon");
        weapon.setWrapText(true);

        HeroPortrait portrait = new HeroPortrait(hero.getPortraitPath(), hero.getName(), PORTRAIT_SIZE);

        VBox info = new VBox(4, name, weapon);
        info.setAlignment(Pos.TOP_LEFT);

        HBox row = new HBox(10, portrait, info);
        row.setAlignment(Pos.CENTER_LEFT);

        // Armor above health, pinned to the bottom-right corner.
        VBox corner = new VBox(2, armor, health);
        corner.setAlignment(Pos.BOTTOM_CENTER);
        corner.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);

        StackPane layer = new StackPane(row, corner);
        StackPane.setAlignment(row, Pos.CENTER_LEFT);
        StackPane.setAlignment(corner, Pos.BOTTOM_RIGHT);
        layer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox.setVgrow(layer, Priority.ALWAYS);

        getChildren().add(layer);
        refresh();
    }

    @Override
    public void refresh() {
        Hero hero = getCharacter();
        name.setText(hero.getName());
        health.setText(String.valueOf(hero.getHealth()));
        int armorValue = hero.getArmor();
        armor.setText(String.valueOf(armorValue));
        // Hide the shield completely (no empty space) when there is no armor.
        armor.setVisible(armorValue > 0);
        armor.setManaged(armorValue > 0);
        Weapon w = hero.getWeapon();
        weapon.setText(w == null ? "" : "⚔ " + w.getName() + " " + w.getAttack() + "/" + w.getDurability());
        setStyleFlag("damaged", hero.getHealth() < hero.getMaxHealth());
    }
}
