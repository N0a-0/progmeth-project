package application;

/**
 * Entry point of the program. This class does not extend
 * {@link javafx.application.Application}, which lets the exported jar
 * start JavaFX without extra command-line options.
 */
public final class Launcher {

    private Launcher() {
    }

    /**
     * Starts the game.
     *
     * @param args command-line arguments, passed on to JavaFX
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
