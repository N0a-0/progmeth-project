package gui.component;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import logic.character.Hero;
import logic.character.Weapon;

/**
 * A hero portrait: name, health, armor and the equipped weapon.
 */
public class HeroView extends CharacterView<Hero> {

    public static final double WIDTH = 150;
    public static final double HEIGHT = 120;

    private final Label name = new Label();
    private final Label health = new Label();
    private final Label armor = new Label();
    private final Label weapon = new Label();

    public HeroView(Hero hero) {
        super(hero, "hero");
        CardView.fixSize(this, WIDTH, HEIGHT);

        name.getStyleClass().add("hero-name");
        health.getStyleClass().add("stat-health");
        armor.getStyleClass().add("stat-armor");
        weapon.getStyleClass().add("hero-weapon");

        HBox stats = new HBox(14, health, armor);
        stats.setAlignment(Pos.CENTER);
        getChildren().addAll(name, stats, weapon);
        refresh();
    }

    @Override
    public void refresh() {
        Hero hero = getCharacter();
        name.setText(hero.getName());
        health.setText("♥ " + hero.getHealth() + "/" + hero.getMaxHealth());
        armor.setText(hero.getArmor() > 0 ? "⛨ " + hero.getArmor() : "");
        Weapon w = hero.getWeapon();
        weapon.setText(w == null ? "" : "⚔ " + w.getName() + " " + w.getAttack() + "/" + w.getDurability());
    }
}
