package logic.effect;

import logic.character.Damageable;
import logic.game.GameManager;
import logic.game.Player;

/**
 * Deals damage to the enemy hero based on how many spells the source player
 * has already cast this turn (the spell holding this effect is not counted yet).
 */
public class DamagePerSpellEffect implements Effect {

    private final int damagePerSpell;
    private final int maxDamage;

    /**
     * @param damagePerSpell damage for each spell already cast this turn
     * @param maxDamage      highest damage this effect can deal
     * @throws IllegalArgumentException if a value is 0 or less
     */
    public DamagePerSpellEffect(int damagePerSpell, int maxDamage) {
        if (damagePerSpell <= 0 || maxDamage <= 0) {
            throw new IllegalArgumentException("Damage values must be > 0");
        }
        this.damagePerSpell = damagePerSpell;
        this.maxDamage = maxDamage;
    }

    /** @return the damage this effect would deal right now for the given player */
    public int damageFor(Player source) {
        return Math.min(maxDamage, damagePerSpell * source.getSpellsCastThisTurn());
    }

    @Override
    public void apply(GameManager game, Player source, Damageable target) {
        game.getOpponentOf(source).getHero().takeDamage(damageFor(source));
    }

    /** @return damage for each spell already cast this turn */
    public int getDamagePerSpell() {
        return damagePerSpell;
    }

    /** @return highest damage this effect can deal */
    public int getMaxDamage() {
        return maxDamage;
    }
}
