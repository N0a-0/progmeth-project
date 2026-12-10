package logic.card;

import logic.character.Weapon;
import logic.effect.Effect;
import logic.game.GameManager;
import logic.game.Player;

/**
 * A card that equips a weapon to the owner's hero.
 */
public class WeaponCard extends Card {

    private final int attack;
    private final int durability;
    private final Effect afterAttackEffect;

    /**
     * @param afterAttackEffect effect applied each time the hero attacks with this weapon,
     *                          or {@code null} for none
     */
    public WeaponCard(String name, int manaCost, Rarity rarity, String description,
                      int attack, int durability, Effect afterAttackEffect) {
        super(name, manaCost, rarity, description);
        if (attack <= 0 || durability <= 0) {
            throw new IllegalArgumentException("Weapon attack and durability must be > 0");
        }
        this.attack = attack;
        this.durability = durability;
        this.afterAttackEffect = afterAttackEffect;
    }

    /** A plain weapon card without a special effect. */
    public WeaponCard(String name, int manaCost, Rarity rarity, String description,
                      int attack, int durability) {
        this(name, manaCost, rarity, description, attack, durability, null);
    }

    @Override
    public void validate(GameManager game, Player owner, PlayContext context) {
        // A weapon can always be equipped; it replaces the old one.
    }

    @Override
    public void play(GameManager game, Player owner, PlayContext context) {
        owner.getHero().equipWeapon(new Weapon(getName(), attack, durability, afterAttackEffect));
    }

    @Override
    public WeaponCard copy() {
        return new WeaponCard(getName(), getManaCost(), getRarity(), getDescription(),
                attack, durability, afterAttackEffect);
    }

    /** @return attack of the weapon this card equips */
    public int getAttack() {
        return attack;
    }

    /** @return starting durability of the weapon this card equips */
    public int getDurability() {
        return durability;
    }

    /** @return effect applied after the hero attacks, or {@code null} */
    public Effect getAfterAttackEffect() {
        return afterAttackEffect;
    }
}
