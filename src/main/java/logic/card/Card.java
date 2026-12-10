package logic.card;

import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

/**
 * Base class of every card in the game.
 * Shared data (name, mana cost, rarity) lives here, while each subclass
 * decides what happens when the card is played.
 */
public abstract class Card {

    private final String name;
    private final int manaCost;
    private final Rarity rarity;
    private final String description;

    /**
     * Sets the data shared by all cards.
     *
     * @param name        card name; must not be null or blank
     * @param manaCost    mana needed to play the card; must not be negative
     * @param rarity      card rarity, or {@code null} for {@link Rarity#COMMON}
     * @param description card text, or {@code null} for no text
     * @throws IllegalArgumentException if the name is blank or the mana cost is negative
     */
    protected Card(String name, int manaCost, Rarity rarity, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Card name must not be empty");
        }
        if (manaCost < 0) {
            throw new IllegalArgumentException("Mana cost must not be negative");
        }
        this.name = name;
        this.manaCost = manaCost;
        this.rarity = (rarity == null) ? Rarity.COMMON : rarity;
        this.description = (description == null) ? "" : description;
    }

    /**
     * Checks card-specific requirements before the card is played.
     * Mana and "card is in hand" are already checked by {@link GameManager}.
     *
     * @throws InvalidActionException if the card cannot be played with this context
     */
    public abstract void validate(GameManager game, Player owner, PlayContext context)
            throws InvalidActionException;

    /**
     * Applies the card's result. Called only after {@link #validate} passed
     * and the mana has been paid.
     */
    public abstract void play(GameManager game, Player owner, PlayContext context);

    /** @return a new independent copy of this card (used when building decks) */
    public abstract Card copy();

    /** @return the card name */
    public String getName() {
        return name;
    }

    /** @return mana needed to play this card */
    public int getManaCost() {
        return manaCost;
    }

    /** @return the card rarity (never {@code null}) */
    public Rarity getRarity() {
        return rarity;
    }

    /** @return card text shown to the player (empty if the card has none) */
    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return name + " (" + manaCost + ")";
    }
}
