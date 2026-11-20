package gui.component;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import logic.card.Card;
import logic.card.MinionCard;
import logic.card.SpellCard;
import logic.card.WeaponCard;

/**
 * A card drawn in the hand (or in the mulligan).
 * Shows mana cost, name, type, description and stats.
 */
public class CardView extends VBox {

    public static final double WIDTH = 120;
    public static final double HEIGHT = 170;

    private final Card card;

    public CardView(Card card) {
        this.card = card;
        getStyleClass().addAll("card", "rarity-" + card.getRarity().name().toLowerCase());
        setPrefSize(WIDTH, HEIGHT);
        setMinSize(WIDTH, HEIGHT);
        setMaxSize(WIDTH, HEIGHT);
        setSpacing(4);
        build();
    }

    private void build() {
        Label cost = new Label(String.valueOf(card.getManaCost()));
        cost.getStyleClass().add("card-cost");
        HBox header = new HBox(6, cost);
        header.setAlignment(Pos.CENTER_LEFT);
        if (card instanceof MinionCard minion && minion.getBloodCost() > 0) {
            Label blood = new Label("☠ " + minion.getBloodCost());
            blood.getStyleClass().add("card-blood");
            header.getChildren().add(blood);
        }

        Label name = new Label(card.getName());
        name.getStyleClass().add("card-name");
        name.setWrapText(true);

        Label type = new Label(typeName());
        type.getStyleClass().add("card-type");

        Label description = new Label(card.getDescription());
        description.getStyleClass().add("card-description");
        description.setWrapText(true);
        VBox.setVgrow(description, Priority.ALWAYS);
        description.setMaxHeight(Double.MAX_VALUE);

        getChildren().addAll(header, name, type, description);

        String stats = statsText();
        if (!stats.isEmpty()) {
            Label statLabel = new Label(stats);
            statLabel.getStyleClass().add("card-stats");
            statLabel.setMaxWidth(Double.MAX_VALUE);
            statLabel.setAlignment(Pos.CENTER);
            getChildren().add(statLabel);
        }

        Tooltip.install(this, new Tooltip(card.getName() + "\n" + card.getDescription()));
    }

    private String typeName() {
        if (card instanceof MinionCard) {
            return "Minion";
        } else if (card instanceof SpellCard) {
            return "Spell";
        } else if (card instanceof WeaponCard) {
            return "Weapon";
        }
        return "";
    }

    private String statsText() {
        if (card instanceof MinionCard minion) {
            return minion.getAttack() + " / " + minion.getHealth();
        } else if (card instanceof WeaponCard weapon) {
            return weapon.getAttack() + " / " + weapon.getDurability();
        }
        return "";
    }

    /** Highlights the card as playable (enough mana). */
    public void setPlayable(boolean playable) {
        setStyleFlag("playable", playable);
    }

    /** Marks the card as selected (mulligan or waiting for a target). */
    public void setMarked(boolean marked) {
        setStyleFlag("marked", marked);
    }

    private void setStyleFlag(String styleClass, boolean on) {
        getStyleClass().remove(styleClass);
        if (on) {
            getStyleClass().add(styleClass);
        }
    }

    public Card getCard() {
        return card;
    }

    /** Small helper used by board views to keep a fixed size. */
    static void fixSize(Region region, double width, double height) {
        region.setPrefSize(width, height);
        region.setMinSize(width, height);
        region.setMaxSize(width, height);
    }
}
