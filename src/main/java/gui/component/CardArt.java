package gui.component;

import gui.ImageCache;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import logic.card.Card;
import logic.card.MinionCard;
import logic.card.SpellCard;
import logic.card.WeaponCard;

/**
 * The picture area of a card. The image file is found from the card name:
 * "Ember Imp" -> ember_imp.png, searched in the sub-folders of /images/cards/
 * (mage, knight, hunter, squealer, neutral, token), then in /images/cards/ itself.
 * The sub-folders only keep the files sorted by class; a file is found in any of them.
 * If there is no file yet, a coloured placeholder with an icon for the card type
 * is shown instead, so cards can get their pictures one by one.
 */
public class CardArt extends StackPane {

    /** Root folder of the card pictures. */
    public static final String FOLDER = "/images/cards/";

    /** Sub-folders of {@link #FOLDER}, searched in this order. "" is the folder itself. */
    private static final String[] SUB_FOLDERS = {
            "mage/", "knight/", "hunter/", "squealer/", "neutral/", "token/", ""
    };

    /** Accepted picture formats, searched in this order. */
    private static final String[] EXTENSIONS = {".png", ".jpg", ".jpeg"};

    /** Space between the frame border and the picture. */
    private static final double INSET = 2;

    /**
     * Builds the picture area: the card's image, or a placeholder icon if there is none.
     *
     * @param card   the card to show
     * @param width  width in pixels
     * @param height height in pixels
     */
    public CardArt(Card card, double width, double height) {
        getStyleClass().addAll("card-art", "art-" + typeKey(card));
        CardView.fixSize(this, width, height);

        Image image = ImageCache.get(imagePathOf(card), false);
        if (image != null) {
            double w = width - INSET * 2;
            double h = height - INSET * 2;
            ImageView view = new ImageView(image);
            view.setViewport(coverViewport(image, w, h));
            view.setFitWidth(w);
            view.setFitHeight(h);
            view.setSmooth(true);
            getChildren().add(view);
        } else {
            Label icon = new Label(placeholderIcon(card));
            icon.getStyleClass().add("card-art-icon");
            getChildren().add(icon);
        }

        Rectangle clip = new Rectangle(width, height);
        clip.setArcWidth(14);
        clip.setArcHeight(14);
        setClip(clip);
    }

    /**
     * @return resource path of the picture for this card, or the default path
     *         (/images/cards/&lt;name&gt;.png) when no file exists yet
     */
    public static String imagePathOf(Card card) {
        String slug = fileNameOf(card);
        for (String folder : SUB_FOLDERS) {
            for (String ext : EXTENSIONS) {
                String path = FOLDER + folder + slug + ext;
                if (CardArt.class.getResource(path) != null) {
                    return path;
                }
            }
        }
        return FOLDER + slug + ".png";
    }

    /** @return file name of the card's picture without extension, e.g. "ember_imp" */
    public static String fileNameOf(Card card) {
        return card.getName().toLowerCase()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
    }

    /** @return "minion", "spell" or "weapon"; used for style classes */
    static String typeKey(Card card) {
        if (card instanceof MinionCard) {
            return "minion";
        } else if (card instanceof SpellCard) {
            return "spell";
        } else if (card instanceof WeaponCard) {
            return "weapon";
        }
        return "other";
    }

    private static String placeholderIcon(Card card) {
        return switch (typeKey(card)) {
            case "minion" -> "♞";
            case "spell" -> "✦";
            case "weapon" -> "⚔";
            default -> "?";
        };
    }

    /**
     * Picks the part of the image that fills the frame without stretching
     * (like CSS "cover"). Extra height is cut a little more from the bottom,
     * because the subject is usually in the upper part of the picture.
     */
    private static Rectangle2D coverViewport(Image image, double frameWidth, double frameHeight) {
        double iw = image.getWidth();
        double ih = image.getHeight();
        double scale = Math.max(frameWidth / iw, frameHeight / ih);
        double vw = frameWidth / scale;
        double vh = frameHeight / scale;
        return new Rectangle2D((iw - vw) / 2, (ih - vh) * 0.4, vw, vh);
    }
}
