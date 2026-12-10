package logic.game;

import logic.character.Hero;
import logic.character.HeroPower;

import java.util.List;
import java.util.function.Supplier;

/**
 * A hero a player can choose before the game: name, portrait, hero power
 * and the pre-made decks that belong to this hero.
 */
public class HeroDefinition {

    private final String name;
    private final String description;
    private final String portraitPath;
    private final Supplier<HeroPower> heroPowerSupplier;
    private final List<DeckDefinition> decks;

    /**
     * @param portraitPath classpath path of the portrait image
     *                     (e.g. "/images/heroes/squealer.png"), or {@code null} for none
     */
    public HeroDefinition(String name, String description, String portraitPath,
                          Supplier<HeroPower> heroPowerSupplier, List<DeckDefinition> decks) {
        if (decks.isEmpty()) {
            throw new IllegalArgumentException("A hero needs at least one deck");
        }
        this.name = name;
        this.description = description;
        this.portraitPath = portraitPath;
        this.heroPowerSupplier = heroPowerSupplier;
        this.decks = List.copyOf(decks);
    }

    /** Hero without a portrait image. */
    public HeroDefinition(String name, String description,
                          Supplier<HeroPower> heroPowerSupplier, List<DeckDefinition> decks) {
        this(name, description, null, heroPowerSupplier, decks);
    }

    /** @return a new Hero object with a fresh hero power for one game */
    public Hero createHero() {
        Hero hero = new Hero(name, heroPowerSupplier.get());
        hero.setPortraitPath(portraitPath);
        return hero;
    }

    /** @return a hero power instance, used by the GUI to show its name and cost */
    public HeroPower previewHeroPower() {
        return heroPowerSupplier.get();
    }

    /** @return true if the deck is one of this hero's decks */
    public boolean hasDeck(DeckDefinition deck) {
        return decks.contains(deck);
    }

    /** @return the hero name */
    public String getName() {
        return name;
    }

    /** @return short text about the hero, shown on the hero selection screen */
    public String getDescription() {
        return description;
    }

    /** @return classpath path of the portrait image, or {@code null} */
    public String getPortraitPath() {
        return portraitPath;
    }

    /** @return the hero's pre-made decks (read-only) */
    public List<DeckDefinition> getDecks() {
        return decks;
    }

    @Override
    public String toString() {
        return name;
    }
}
