package logic.character;

import logic.effect.Effect;

/**
 * The player's hero. Has 20 health, armor that absorbs damage first,
 * an optional weapon and an optional hero power.
 */
public class Hero extends GameCharacter {

    public static final int DEFAULT_MAX_HEALTH = 20;

    private int armor;
    private Weapon weapon;
    private HeroPower heroPower;
    /** Classpath path of the portrait image, or {@code null} for no picture. */
    private String portraitPath;

    public Hero(String name, HeroPower heroPower) {
        super(name, DEFAULT_MAX_HEALTH);
        this.heroPower = heroPower;
    }

    public Hero(String name) {
        this(name, null);
    }

    /** Armor absorbs damage before health is reduced. */
    @Override
    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }
        int absorbed = Math.min(armor, amount);
        armor -= absorbed;
        super.takeDamage(amount - absorbed);
    }

    @Override
    public int getAttack() {
        return (weapon == null) ? 0 : weapon.getAttack();
    }

    @Override
    protected boolean isReadyToAttack() {
        return weapon != null;
    }

    /** After attacking, the weapon loses durability and may break. */
    @Override
    public void onAttackPerformed() {
        super.onAttackPerformed();
        if (weapon != null) {
            weapon.loseDurability();
            if (weapon.isBroken()) {
                weapon = null;
            }
        }
    }

    /** The equipped weapon decides what happens after the hero attacks. */
    @Override
    public Effect getAfterAttackEffect() {
        return (weapon == null) ? null : weapon.getAfterAttackEffect();
    }

    @Override
    public void resetForNewTurn() {
        super.resetForNewTurn();
        if (heroPower != null) {
            heroPower.resetForNewTurn();
        }
    }

    public void gainArmor(int amount) {
        if (amount > 0) {
            armor += amount;
        }
    }

    /**
     * Removes all armor (used by Shield Slam).
     *
     * @return the amount of armor that was removed
     */
    public int removeAllArmor() {
        int removed = armor;
        armor = 0;
        return removed;
    }

    /** Equips a new weapon, replacing the current one. */
    public void equipWeapon(Weapon newWeapon) {
        this.weapon = newWeapon;
    }

    public int getArmor() {
        return armor;
    }

    public Weapon getWeapon() {
        return weapon;
    }

    public HeroPower getHeroPower() {
        return heroPower;
    }

    public void setHeroPower(HeroPower heroPower) {
        this.heroPower = heroPower;
    }

    public String getPortraitPath() {
        return portraitPath;
    }

    public void setPortraitPath(String portraitPath) {
        this.portraitPath = portraitPath;
    }
}
