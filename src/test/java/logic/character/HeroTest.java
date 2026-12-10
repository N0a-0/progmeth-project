package logic.character;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Hero}: starting health, armor and weapons.
 * <p>
 * Armor must absorb damage before health, and a hero can attack only with a
 * weapon that loses durability and breaks. Mistakes here would let heroes
 * die too early or attack without a weapon.
 */
class HeroTest {

    @Test
    void heroStartsWithTwentyHealth() {
        assertEquals(20, new Hero("H").getHealth());
    }

    @Test
    void armorAbsorbsDamageFirst() {
        Hero hero = new Hero("H");
        hero.gainArmor(3);
        hero.takeDamage(5);
        assertEquals(0, hero.getArmor());
        assertEquals(18, hero.getHealth());
    }

    @Test
    void heroNeedsWeaponToAttack() {
        Hero hero = new Hero("H");
        assertFalse(hero.canAttack());
        hero.equipWeapon(new Weapon("Blade", 2, 2));
        assertTrue(hero.canAttack());
    }

    @Test
    void weaponLosesDurabilityAndBreaks() {
        Hero hero = new Hero("H");
        hero.equipWeapon(new Weapon("Blade", 2, 2));
        hero.onAttackPerformed();
        assertEquals(1, hero.getWeapon().getDurability());
        assertFalse(hero.canAttack()); // already attacked this turn

        hero.resetForNewTurn();
        hero.onAttackPerformed();
        assertNull(hero.getWeapon());
    }
}
