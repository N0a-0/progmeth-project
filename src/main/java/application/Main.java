package application;

import gui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX application class. It only sets up the window;
 * screen switching is handled by {@link SceneManager}.
 */
public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("Progmeth Card Game");
        stage.setMinWidth(SceneManager.WIDTH);
        stage.setMinHeight(SceneManager.HEIGHT);
        SceneManager.init(stage);
        SceneManager.showMainMenu();
        stage.show();
    }
}
