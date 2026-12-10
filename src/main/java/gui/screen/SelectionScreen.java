package gui.screen;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Base class of the "pick one option" screens (hero and deck selection).
 * Shows the options as clickable boxes; one can be selected at a time,
 * then the player presses Confirm. Subclasses decide how each option
 * looks and what happens on confirm / back.
 *
 * @param <T> type of the options
 */
public abstract class SelectionScreen<T> extends BaseScreen {

    private final List<T> options;
    private final HBox optionRow = new HBox(20);
    private final Button confirmButton = new Button("Confirm");
    private T selected;

    /**
     * @param styleClass       CSS class of this screen
     * @param options          the choices shown to the player
     * @param initialSelection option selected at the start, or {@code null};
     *                         ignored if it is not one of the options
     */
    protected SelectionScreen(String styleClass, List<T> options, T initialSelection) {
        super(styleClass);
        this.options = List.copyOf(options);
        // List.of(...).contains(null) throws, so check for null first.
        this.selected = (initialSelection != null && this.options.contains(initialSelection))
                ? initialSelection : null;
    }

    /** @return the big title text at the top */
    protected abstract String getTitleText();

    /** @return the smaller hint text under the title */
    protected abstract String getHintText();

    /** Builds the inside of one option box. */
    protected abstract Node buildOptionView(T option);

    /** Called when the player confirms the selected option. */
    protected abstract void onConfirm(T option);

    /** Called when the player presses Back. */
    protected abstract void onBack();

    @Override
    protected Node buildContent() {
        Label title = new Label(getTitleText());
        title.getStyleClass().add("title");
        Label hint = new Label(getHintText());
        hint.getStyleClass().add("subtitle");

        optionRow.setAlignment(Pos.CENTER);

        confirmButton.getStyleClass().add("primary-button");
        confirmButton.setOnAction(event -> {
            if (selected != null) {
                onConfirm(selected);
            }
        });

        Button back = new Button("Back");
        back.getStyleClass().add("secondary-button");
        back.setOnAction(event -> onBack());

        HBox buttons = new HBox(16, back, confirmButton);
        buttons.setAlignment(Pos.CENTER);

        VBox box = new VBox(28, title, hint, optionRow, buttons);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    @Override
    public void refresh() {
        optionRow.getChildren().clear();
        for (T option : options) {
            VBox view = new VBox(8, buildOptionView(option));
            view.getStyleClass().add("choice-box");
            if (option.equals(selected)) {
                view.getStyleClass().add("choice-selected");
            }
            view.setOnMouseClicked(event -> {
                selected = option;
                refresh();
                // Double click confirms right away.
                if (event.getClickCount() == 2) {
                    onConfirm(option);
                }
            });
            optionRow.getChildren().add(view);
        }
        confirmButton.setDisable(selected == null);
    }

    /** Small helper for subclasses: a label with a style class and wrapping. */
    protected static Label styledLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        label.setWrapText(true);
        return label;
    }
}
