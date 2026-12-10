package logic.card;

import logic.effect.Effect;

/**
 * A triggered ability of a minion: when {@code type} happens, {@code effect} is applied.
 * The effect's target is the minion that owns the trigger.
 *
 * @param type   the event that activates the ability
 * @param effect what happens
 */
public record Trigger(TriggerType type, Effect effect) {

    /**
     * Checks that both parts are given.
     *
     * @throws IllegalArgumentException if {@code type} or {@code effect} is {@code null}
     */
    public Trigger {
        if (type == null || effect == null) {
            throw new IllegalArgumentException("A trigger needs a type and an effect");
        }
    }
}
