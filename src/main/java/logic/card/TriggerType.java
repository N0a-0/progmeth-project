package logic.card;

/**
 * Events a minion can react to while it is on the board.
 * The label is shown on the minion in the GUI.
 */
public enum TriggerType {
    /** After the minion's owner casts a spell. */
    AFTER_FRIENDLY_SPELL("Spell Trigger"),
    /** Whenever another minion of the same owner dies (including sacrifices). */
    FRIENDLY_MINION_DIES("Death Trigger");

    private final String label;

    TriggerType(String label) {
        this.label = label;
    }

    /** @return short name of the trigger, shown on the minion in the GUI */
    public String getLabel() {
        return label;
    }
}
