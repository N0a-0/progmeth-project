package logic.game;

import logic.card.Keyword;
import logic.character.Minion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * One player's side of the board. Holds at most 5 minions.
 * A slot can be reserved while a blood-cost minion is being played,
 * so effects that happen in between cannot take its place.
 */
public class Board {

    /** Maximum number of minions on one side of the board. */
    public static final int MAX_SIZE = 5;

    private final List<Minion> minions = new ArrayList<>();
    private int reservedSlots;

    /** @return true if at least one unreserved slot is free */
    public boolean hasSpace() {
        return minions.size() + reservedSlots < MAX_SIZE;
    }

    /** @throws IllegalStateException if the board is full */
    public void add(Minion minion) {
        if (!hasSpace()) {
            throw new IllegalStateException("Board is full");
        }
        minions.add(minion);
    }

    /**
     * Removes a minion from the board.
     *
     * @return true if the minion was on the board
     */
    public boolean remove(Minion minion) {
        return minions.remove(minion);
    }

    /** @return true if the minion is on this board */
    public boolean contains(Minion minion) {
        return minions.contains(minion);
    }

    /**
     * Removes every dead minion from the board.
     *
     * @return the removed minions in board order (left to right)
     */
    public List<Minion> removeDeadMinions() {
        List<Minion> dead = new ArrayList<>();
        Iterator<Minion> iterator = minions.iterator();
        while (iterator.hasNext()) {
            Minion minion = iterator.next();
            if (minion.isDead()) {
                dead.add(minion);
                iterator.remove();
            }
        }
        return dead;
    }

    /** @return true if a living minion with Taunt is on this board */
    public boolean hasTaunt() {
        for (Minion minion : minions) {
            if (!minion.isDead() && minion.hasKeyword(Keyword.TAUNT)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Keeps one slot free for a minion that is about to be placed, so
     * {@link #hasSpace()} counts it as taken. Used while the sacrifices of a
     * blood-cost minion are resolved.
     */
    public void reserveSlot() {
        reservedSlots++;
    }

    /** Frees one reserved slot. Does nothing if no slot is reserved. */
    public void releaseReservation() {
        if (reservedSlots > 0) {
            reservedSlots--;
        }
    }

    /** @return number of minions on the board (reserved slots are not counted) */
    public int size() {
        return minions.size();
    }

    /** @return read-only view of the minions, left to right */
    public List<Minion> getMinions() {
        return Collections.unmodifiableList(minions);
    }
}
