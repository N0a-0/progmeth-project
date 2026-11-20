package logic.game;

/**
 * Thrown when the player tries an action that breaks the game rules
 * (not enough mana, invalid target, board full, ...).
 * The message is meant to be shown to the player in the GUI.
 */
public class InvalidActionException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidActionException(String message) {
        super(message);
    }
}
