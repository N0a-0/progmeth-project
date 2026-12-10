package application;

import gui.SceneManager;
import gui.SoundManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX application class. It only sets up the window;
 * screen switching is handled by {@link SceneManager}.
 */
public class Main extends Application {

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments, passed on to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Progmeth Card Game");
        stage.setMinWidth(SceneManager.WIDTH);
        stage.setMinHeight(SceneManager.HEIGHT);
        SoundManager.preload();
        SceneManager.init(stage);
        SceneManager.showMainMenu();
        stage.show();
    }

    @Override
    public void stop() {
        // Release the music player when the window closes.
        SoundManager.shutdown();
    }
}
