package logic.character;

import logic.effect.Effect;

/**
 * A weapon equipped by a hero. Loses 1 durability each time the hero attacks
 * and breaks when durability reaches 0.
 */
public class Weapon {

    private final String name;
    private final int attack;
    private int durability;
    private final Effect afterAttackEffect;

    /**
     * @param afterAttackEffect effect applied each time the hero attacks with this weapon,
     *                          or {@code null} for none
     */
    public Weapon(String name, int attack, int durability, Effect afterAttackEffect) {
        if (attack <= 0 || durability <= 0) {
            throw new IllegalArgumentException("Weapon attack and durability must be > 0");
        }
        this.name = name;
        this.attack = attack;
        this.durability = durability;
        this.afterAttackEffect = afterAttackEffect;
    }

    /** A plain weapon without a special effect. */
    public Weapon(String name, int attack, int durability) {
        this(name, attack, durability, null);
    }

    /** Reduces durability by 1 (called after the hero attacks). */
    public void loseDurability() {
        if (durability > 0) {
            durability--;
        }
    }

    /** @return true when durability has reached 0 */
    public boolean isBroken() {
        return durability <= 0;
    }

    /** @return the weapon name */
    public String getName() {
        return name;
    }

    /** @return damage the hero deals when attacking with this weapon */
    public int getAttack() {
        return attack;
    }

    /** @return number of attacks left before the weapon breaks */
    public int getDurability() {
        return durability;
    }

    /** @return effect applied after the hero attacks, or {@code null} */
    public Effect getAfterAttackEffect() {
        return afterAttackEffect;
    }
}
