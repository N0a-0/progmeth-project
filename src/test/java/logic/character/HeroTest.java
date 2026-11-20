package logic.character;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeroTest {

    @Test
    void heroStartsWithThirtyHealth() {
        assertEquals(30, new Hero("H").getHealth());
    }

    @Test
    void armorAbsorbsDamageFirst() {
        Hero hero = new Hero("H");
        hero.gainArmor(3);
        hero.takeDamage(5);
        assertEquals(0, hero.getArmor());
        assertEquals(28, hero.getHealth());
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
