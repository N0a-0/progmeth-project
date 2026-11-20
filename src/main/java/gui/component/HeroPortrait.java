package gui.component;

import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Square hero picture with rounded corners. Tall images are cropped to a
 * square around the face. If the hero has no image (or it cannot be loaded)
 * the first letter of the hero's name is shown instead.
 */
public class HeroPortrait extends StackPane {

    /** Images are loaded once and shared, since the same hero is drawn every refresh. */
    private static final Map<String, Image> CACHE = new HashMap<>();

    public HeroPortrait(String imagePath, String heroName, double size) {
        getStyleClass().add("hero-portrait");
        setPrefSize(size, size);
        setMinSize(size, size);
        setMaxSize(size, size);

        Image image = loadImage(imagePath);
        if (image != null) {
            ImageView view = new ImageView(image);
            view.setViewport(squareViewport(image));
            view.setFitWidth(size);
            view.setFitHeight(size);
            view.setSmooth(true);
            getChildren().add(view);
        } else {
            Label letter = new Label(heroName.isEmpty() ? "?" : heroName.substring(0, 1));
            letter.getStyleClass().add("hero-portrait-letter");
            letter.setStyle("-fx-font-size: " + (size * 0.5) + "px;");
            getChildren().add(letter);
        }

        Rectangle clip = new Rectangle(size, size);
        clip.setArcWidth(size * 0.25);
        clip.setArcHeight(size * 0.25);
        setClip(clip);
    }

    /**
     * Crops a non-square image to a square. For a tall image the square is taken
     * a little above the middle, where faces usually are.
     */
    private static Rectangle2D squareViewport(Image image) {
        double w = image.getWidth();
        double h = image.getHeight();
        double side = Math.min(w, h);
        double x = (w - side) / 2;
        double y = (h > w) ? (h - side) * 0.35 : 0;
        return new Rectangle2D(x, y, side, side);
    }

    private static Image loadImage(String path) {
        if (path == null) {
            return null;
        }
        if (CACHE.containsKey(path)) {
            return CACHE.get(path);
        }
        Image image = null;
        try (InputStream in = HeroPortrait.class.getResourceAsStream(path)) {
            if (in != null) {
                image = new Image(in);
            } else {
                System.err.println("Hero image not found: " + path);
            }
        } catch (Exception e) {
            System.err.println("Cannot load hero image " + path + ": " + e.getMessage());
        }
        CACHE.put(path, image);
        return image;
    }
}
