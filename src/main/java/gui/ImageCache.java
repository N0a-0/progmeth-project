package gui;

import javafx.scene.image.Image;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads images from the resources folder once and shares them, since the
 * same picture (a hero, a card) is drawn again on every refresh.
 * A missing or broken image is cached as {@code null} so it is not looked up again.
 */
public final class ImageCache {

    private static final Map<String, Image> CACHE = new HashMap<>();

    private ImageCache() {
        // Utility class, not meant to be instantiated.
    }

    /**
     * @param path          resource path, e.g. "/images/cards/ember_imp.png"
     * @param warnIfMissing print a warning (only on the first lookup) when the file is not found
     * @return the image, or {@code null} if it does not exist or cannot be read
     */
    public static Image get(String path, boolean warnIfMissing) {
        if (path == null) {
            return null;
        }
        if (CACHE.containsKey(path)) {
            return CACHE.get(path);
        }
        Image image = null;
        try (InputStream in = ImageCache.class.getResourceAsStream(path)) {
            if (in != null) {
                image = new Image(in);
                if (image.isError()) {
                    System.err.println("Cannot read image: " + path);
                    image = null;
                }
            } else if (warnIfMissing) {
                System.err.println("Image not found: " + path);
            }
        } catch (Exception e) {
            System.err.println("Cannot load image " + path + ": " + e.getMessage());
        }
        CACHE.put(path, image);
        return image;
    }
}
