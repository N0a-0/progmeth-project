package logic.card;

import logic.character.Damageable;
import logic.character.Minion;

import java.util.List;

/**
 * Extra choices the player makes when playing a card:
 * a target (for targeted spells) and minions to sacrifice (for blood cost).
 *
 * @param target     chosen target, or {@code null} when the card needs no target
 * @param sacrifices own minions to sacrifice for the blood cost (never null)
 */
public record PlayContext(Damageable target, List<Minion> sacrifices) {

    /**
     * Copies the sacrifice list so it cannot change later.
     * A {@code null} list becomes an empty list.
     */
    public PlayContext {
        sacrifices = (sacrifices == null) ? List.of() : List.copyOf(sacrifices);
    }

    /** @return a context with no target and no sacrifices */
    public static PlayContext none() {
        return new PlayContext(null, List.of());
    }

    /** @return a context with only a target */
    public static PlayContext withTarget(Damageable target) {
        return new PlayContext(target, List.of());
    }

    /** @return a context with only sacrifices */
    public static PlayContext withSacrifices(List<Minion> sacrifices) {
        return new PlayContext(null, sacrifices);
    }
}
