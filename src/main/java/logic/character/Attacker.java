package logic.character;

/**
 * Anything that can attack (heroes with a weapon and minions).
 */
public interface Attacker {

    int getAttack();

    /** @return true if this attacker is allowed to attack right now */
    boolean canAttack();

    /** Called by the game after this attacker has attacked. */
    void onAttackPerformed();
}
