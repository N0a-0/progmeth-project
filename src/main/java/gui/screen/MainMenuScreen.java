package gui.screen;

import gui.SceneManager;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * First screen: start a 2-player game on this computer or quit.
 */
public class MainMenuScreen extends BaseScreen {

    /** Builds the main menu. */
    public MainMenuScreen() {
        super("main-menu");
        init();
    }

    @Override
    protected Node buildContent() {
        Label title = new Label("Progmeth Card Game");
        title.getStyleClass().add("title");
        Label subtitle = new Label("2 players - 1 computer");
        subtitle.getStyleClass().add("subtitle");

        Button start = new Button("Start Game");
        start.getStyleClass().add("primary-button");
        start.setOnAction(event -> SceneManager.startNewGame());

        Button exit = new Button("Exit");
        exit.getStyleClass().add("secondary-button");
        exit.setOnAction(event -> Platform.exit());

        VBox box = new VBox(18, title, subtitle, start, exit);
        box.setAlignment(Pos.CENTER);
        return box;
    }
}
