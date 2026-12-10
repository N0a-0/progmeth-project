package gui.component;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.text.TextAlignment;
import logic.card.Card;
import logic.card.MinionCard;
import logic.card.WeaponCard;

/**
 * A card drawn in the hand (or in the mulligan), laid out like a
 * Hearthstone card:
 * <pre>
 *  (cost)              (blood)
 *  +----------------------+
 *  |         art          |
 *  +----------------------+
 *  [       name ribbon     ]
 *             &lt;&gt;   rarity gem
 *       description text
 *  (atk)      type      (hp)
 * </pre>
 * Everything is placed in one StackPane with fixed offsets, because the
 * card always has the same size.
 */
public class CardView extends StackPane {

    /** Width of a card in pixels. */
    public static final double WIDTH = 120;
    /** Height of a card in pixels. */
    public static final double HEIGHT = 170;

    // Offsets from the top of the card (inside the border).
    private static final double ART_TOP = 6;
    private static final double ART_WIDTH = 104;
    private static final double ART_HEIGHT = 58;
    private static final double RIBBON_TOP = 56;
    private static final double RIBBON_WIDTH = 112;
    private static final double RIBBON_HEIGHT = 20;
    private static final double GEM_TOP = 74;
    private static final double GEM_SIZE = 8;
    private static final double TEXT_TOP = 82;
    private static final double TEXT_WIDTH = 104;
    private static final double TEXT_HEIGHT = 54;
    private static final double BADGE_SIZE = 26;
    private static final int LONG_NAME = 15;

    private final Card card;

    /**
     * Draws the given card.
     *
     * @param card the card to show
     */
    public CardView(Card card) {
        this.card = card;
        getStyleClass().addAll("card",
                "rarity-" + card.getRarity().name().toLowerCase(),
                "type-" + CardArt.typeKey(card));
        fixSize(this, WIDTH, HEIGHT);
        build();
    }

    private void build() {
        place(new CardArt(card, ART_WIDTH, ART_HEIGHT), Pos.TOP_CENTER, ART_TOP);
        place(buildNameRibbon(), Pos.TOP_CENTER, RIBBON_TOP);
        place(buildRarityGem(), Pos.TOP_CENTER, GEM_TOP);
        place(buildDescription(), Pos.TOP_CENTER, TEXT_TOP);

        Label type = new Label(typeName());
        type.getStyleClass().add("card-type");
        placeBottom(type, Pos.BOTTOM_CENTER);

        Label cost = badge(String.valueOf(card.getManaCost()), "card-cost-gem");
        placeCorner(cost, Pos.TOP_LEFT);

        if (card instanceof MinionCard minion && minion.getBloodCost() > 0) {
            Label blood = badge(String.valueOf(minion.getBloodCost()), "card-blood-badge");
            Tooltip.install(blood, new Tooltip("Blood cost: sacrifice "
                    + minion.getBloodCost() + " minion(s)"));
            placeCorner(blood, Pos.TOP_RIGHT);
        }

        addStatBadges();

        Tooltip.install(this, new Tooltip(card.getName() + "\n" + card.getDescription()));
    }

    private Label buildNameRibbon() {
        Label name = new Label(card.getName());
        name.getStyleClass().add("card-name-ribbon");
        if (card.getName().length() > LONG_NAME) {
            name.getStyleClass().add("long-name");
        }
        name.setAlignment(Pos.CENTER);
        fixSize(name, RIBBON_WIDTH, RIBBON_HEIGHT);
        return name;
    }

    private Region buildRarityGem() {
        Region gem = new Region();
        gem.getStyleClass().addAll("rarity-gem", "gem-" + card.getRarity().name().toLowerCase());
        fixSize(gem, GEM_SIZE, GEM_SIZE);
        gem.setRotate(45);
        return gem;
    }

    private Label buildDescription() {
        Label description = new Label(card.getDescription());
        description.getStyleClass().add("card-description");
        description.setWrapText(true);
        description.setTextAlignment(TextAlignment.CENTER);
        description.setAlignment(Pos.CENTER);
        fixSize(description, TEXT_WIDTH, TEXT_HEIGHT);
        return description;
    }

    /** Attack and health (minion) or attack and durability (weapon). Spells have none. */
    private void addStatBadges() {
        int attack;
        int second;
        String secondStyle;
        if (card instanceof MinionCard minion) {
            attack = minion.getAttack();
            second = minion.getHealth();
            secondStyle = "card-health-badge";
        } else if (card instanceof WeaponCard weapon) {
            attack = weapon.getAttack();
            second = weapon.getDurability();
            secondStyle = "card-durability-badge";
        } else {
            return;
        }
        placeCorner(badge(String.valueOf(attack), "card-attack-badge"), Pos.BOTTOM_LEFT);
        placeCorner(badge(String.valueOf(second), secondStyle), Pos.BOTTOM_RIGHT);
    }

    private static Label badge(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().addAll("card-badge", styleClass);
        label.setAlignment(Pos.CENTER);
        fixSize(label, BADGE_SIZE, BADGE_SIZE);
        return label;
    }

    private void place(Node node, Pos pos, double top) {
        StackPane.setAlignment(node, pos);
        StackPane.setMargin(node, new Insets(top, 0, 0, 0));
        getChildren().add(node);
    }

    private void placeBottom(Node node, Pos pos) {
        StackPane.setAlignment(node, pos);
        StackPane.setMargin(node, new Insets(0, 0, 6, 0));
        getChildren().add(node);
    }

    private void placeCorner(Node node, Pos pos) {
        StackPane.setAlignment(node, pos);
        StackPane.setMargin(node, new Insets(1));
        getChildren().add(node);
    }

    private String typeName() {
        return switch (CardArt.typeKey(card)) {
            case "minion" -> "Minion";
            case "spell" -> "Spell";
            case "weapon" -> "Weapon";
            default -> "";
        };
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

    /** @return the card shown by this view */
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
