package logic.character;

/**
 * A weapon equipped by a hero. Loses 1 durability each time the hero attacks
 * and breaks when durability reaches 0.
 */
public class Weapon {

    private final String name;
    private final int attack;
    private int durability;

    public Weapon(String name, int attack, int durability) {
        if (attack <= 0 || durability <= 0) {
            throw new IllegalArgumentException("Weapon attack and durability must be > 0");
        }
        this.name = name;
        this.attack = attack;
        this.durability = durability;
    }

    /** Reduces durability by 1 (called after the hero attacks). */
    public void loseDurability() {
        if (durability > 0) {
            durability--;
        }
    }

    public boolean isBroken() {
        return durability <= 0;
    }

    public String getName() {
        return name;
    }

    public int getAttack() {
        return attack;
    }

    public int getDurability() {
        return durability;
    }
}
