package logic.card;

import logic.character.Weapon;
import logic.game.GameManager;
import logic.game.Player;

/**
 * A card that equips a weapon to the owner's hero.
 */
public class WeaponCard extends Card {

    private final int attack;
    private final int durability;

    public WeaponCard(String name, int manaCost, Rarity rarity, String description,
                      int attack, int durability) {
        super(name, manaCost, rarity, description);
        if (attack <= 0 || durability <= 0) {
            throw new IllegalArgumentException("Weapon attack and durability must be > 0");
        }
        this.attack = attack;
        this.durability = durability;
    }

    @Override
    public void validate(GameManager game, Player owner, PlayContext context) {
        // A weapon can always be equipped; it replaces the old one.
    }

    @Override
    public void play(GameManager game, Player owner, PlayContext context) {
        owner.getHero().equipWeapon(new Weapon(getName(), attack, durability));
    }

    @Override
    public WeaponCard copy() {
        return new WeaponCard(getName(), getManaCost(), getRarity(), getDescription(),
                attack, durability);
    }

    public int getAttack() {
        return attack;
    }

    public int getDurability() {
        return durability;
    }
}
