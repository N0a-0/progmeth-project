package gui.component;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import logic.card.Keyword;
import logic.character.Minion;

/**
 * A minion on the board: name, attack / health and status icons.
 * Hovering shows the card text (e.g. its Deathrattle).
 */
public class MinionView extends CharacterView<Minion> {

    public static final double WIDTH = 110;
    public static final double HEIGHT = 130;

    private final Label name = new Label();
    private final Label status = new Label();
    private final Label attack = new Label();
    private final Label health = new Label();

    public MinionView(Minion minion) {
        super(minion, "minion");
        CardView.fixSize(this, WIDTH, HEIGHT);

        name.getStyleClass().add("minion-name");
        name.setWrapText(true);
        status.getStyleClass().add("minion-status");
        attack.getStyleClass().add("stat-attack");
        health.getStyleClass().add("stat-health");

        HBox stats = new HBox(16, attack, health);
        stats.setAlignment(Pos.CENTER);
        getChildren().addAll(status, name, stats);

        String text = minion.getCard().getDescription();
        if (!text.isBlank()) {
            Tooltip.install(this, new Tooltip(minion.getName() + "\n" + text));
        }
        refresh();
    }

    @Override
    public void refresh() {
        Minion minion = getCharacter();
        name.setText(minion.getName());
        attack.setText("⚔ " + minion.getAttack());
        health.setText("♥ " + minion.getHealth());

        String icons = "";
        if (minion.isSummoningSick()) {
            icons += "Zzz ";
        }
        if (minion.hasKeyword(Keyword.CHARGE)) {
            icons += "Charge ";
        }
        if (minion.hasDeathrattle()) {
            icons += "Deathrattle";
        }
        status.setText(icons.trim());
        setStyleFlag("damaged", minion.getHealth() < minion.getMaxHealth());
    }
}
