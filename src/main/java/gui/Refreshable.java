package gui;

/**
 * A GUI element that redraws itself from the current game state.
 * The GUI never stores its own copy of the game data; after every action
 * it simply calls refresh() on what is visible.
 */
public interface Refreshable {

    /** Redraws this element from the current game state. */
    void refresh();
}
