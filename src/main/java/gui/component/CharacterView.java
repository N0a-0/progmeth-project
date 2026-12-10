package gui.component;

import gui.Refreshable;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import logic.character.GameCharacter;

/**
 * Base class of things on the board that can attack or be targeted
 * (minions and heroes). Holds the shared highlight states.
 */
public abstract class CharacterView<T extends GameCharacter> extends VBox implements Refreshable {

    private final T character;

    /**
     * @param character  the hero or minion shown by this view
     * @param styleClass extra CSS class, e.g. "hero" or "minion"
     */
    protected CharacterView(T character, String styleClass) {
        this.character = character;
        getStyleClass().addAll("character", styleClass);
        setAlignment(Pos.CENTER);
        setSpacing(4);
    }

    /** @return the hero or minion shown by this view */
    public T getCharacter() {
        return character;
    }

    /** This character is the attacker the player selected. */
    public void setSelected(boolean on) {
        setStyleFlag("selected", on);
    }

    /** This character can be clicked as a target right now. */
    public void setTargetable(boolean on) {
        setStyleFlag("targetable", on);
    }

    /** This character is ready to attack this turn. */
    public void setReady(boolean on) {
        setStyleFlag("ready", on);
    }

    /** This minion is chosen as a sacrifice for a blood cost card. */
    public void setSacrificed(boolean on) {
        setStyleFlag("sacrificed", on);
    }

    /** Adds the CSS class when {@code on} is true, otherwise removes it. */
    protected void setStyleFlag(String styleClass, boolean on) {
        getStyleClass().remove(styleClass);
        if (on) {
            getStyleClass().add(styleClass);
        }
    }
}
