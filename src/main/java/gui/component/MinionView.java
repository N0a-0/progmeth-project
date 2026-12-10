package gui.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import logic.card.Keyword;
import logic.character.Minion;

import java.util.ArrayList;
import java.util.List;

/**
 * A minion on the board, drawn in the same style as the cards in hand:
 * picture on top (dimmed with "Zzz" while it cannot attack yet), name and
 * keywords below it, attack (bottom-left) and health (bottom-right) badges.
 * Hovering shows the card text (e.g. its Deathrattle).
 */
public class MinionView extends CharacterView<Minion> {

    /** Width of a minion on the board in pixels. */
    public static final double WIDTH = 110;
    /** Height of a minion on the board in pixels. */
    public static final double HEIGHT = 130;

    private static final double ART_WIDTH = 90;
    private static final double ART_HEIGHT = 54;
    private static final double NAME_TOP = 57;
    private static final double KEYWORDS_TOP = 73;
    private static final double BADGE_SIZE = 26;
    private static final int LONG_NAME = 14;

    private final Label sleep = new Label("Zzz");
    private final Label name = new Label();
    private final Label keywords = new Label();
    private final Label attack = new Label();
    private final Label health = new Label();

    /**
     * Builds the view and fills it with the minion's current values.
     *
     * @param minion the minion to show
     */
    public MinionView(Minion minion) {
        super(minion, "minion");
        CardView.fixSize(this, WIDTH, HEIGHT);

        // Picture with the "Zzz" layer on top of it.
        sleep.getStyleClass().add("minion-sleep");
        sleep.setAlignment(Pos.CENTER);
        sleep.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        StackPane art = new StackPane(new CardArt(minion.getCard(), ART_WIDTH, ART_HEIGHT), sleep);
        CardView.fixSize(art, ART_WIDTH, ART_HEIGHT);

        name.getStyleClass().add("minion-name");
        if (minion.getName().length() > LONG_NAME) {
            name.getStyleClass().add("long-name");
        }
        name.setMaxWidth(ART_WIDTH + 4);
        keywords.getStyleClass().add("minion-keywords");
        attack.getStyleClass().addAll("card-badge", "card-attack-badge");
        health.getStyleClass().addAll("card-badge", "card-health-badge");
        for (Label badge : List.of(attack, health)) {
            badge.setAlignment(Pos.CENTER);
            CardView.fixSize(badge, BADGE_SIZE, BADGE_SIZE);
        }

        StackPane layer = new StackPane();
        place(layer, art, Pos.TOP_CENTER, new Insets(0));
        place(layer, name, Pos.TOP_CENTER, new Insets(NAME_TOP, 0, 0, 0));
        place(layer, keywords, Pos.TOP_CENTER, new Insets(KEYWORDS_TOP, 0, 0, 0));
        place(layer, attack, Pos.BOTTOM_LEFT, new Insets(0));
        place(layer, health, Pos.BOTTOM_RIGHT, new Insets(0));
        layer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox.setVgrow(layer, Priority.ALWAYS);
        getChildren().add(layer);

        String text = minion.getCard().getDescription();
        if (!text.isBlank()) {
            Tooltip.install(this, new Tooltip(minion.getName() + "\n" + text));
        }
        refresh();
    }

    private static void place(StackPane layer, Node node, Pos pos, Insets margin) {
        StackPane.setAlignment(node, pos);
        StackPane.setMargin(node, margin);
        layer.getChildren().add(node);
    }

    @Override
    public void refresh() {
        Minion minion = getCharacter();
        name.setText(minion.getName());
        attack.setText(String.valueOf(minion.getAttack()));
        health.setText(String.valueOf(minion.getHealth()));

        // A Charge minion is never shown asleep, because it can attack right away.
        sleep.setVisible(minion.isSummoningSick() && !minion.hasKeyword(Keyword.CHARGE));

        List<String> words = new ArrayList<>();
        if (minion.hasKeyword(Keyword.CHARGE)) {
            words.add("Charge");
        }
        if (minion.hasDeathrattle()) {
            words.add("Deathrattle");
        }
        if (minion.hasKeyword(Keyword.TAUNT)) {
            words.add("Taunt");
        }
        if (minion.getTrigger() != null) {
            words.add(minion.getTrigger().type().getLabel());
        }
        keywords.setText(String.join(" · ", words));

        setStyleFlag("damaged", minion.getHealth() < minion.getMaxHealth());
        setStyleFlag("taunt", minion.hasKeyword(Keyword.TAUNT));
    }
}
