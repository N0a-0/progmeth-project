package logic.card;

import logic.effect.Effect;
import logic.game.GameManager;
import logic.game.InvalidActionException;
import logic.game.Player;

/**
 * A card that produces an immediate effect and then disappears.
 */
public class SpellCard extends Card {

    private final Effect effect;

    public SpellCard(String name, int manaCost, Rarity rarity, String description, Effect effect) {
        super(name, manaCost, rarity, description);
        if (effect == null) {
            throw new IllegalArgumentException("A spell must have an effect");
        }
        this.effect = effect;
    }

    @Override
    public void validate(GameManager game, Player owner, PlayContext context)
            throws InvalidActionException {
        if (effect.requiresTarget()) {
            if (context.target() == null) {
                throw new InvalidActionException("This spell needs a target");
            }
            if (context.target().isDead()) {
                throw new InvalidActionException("The target is already dead");
            }
            effect.validateTarget(game, owner, context.target());
        }
    }

    @Override
    public void play(GameManager game, Player owner, PlayContext context) {
        effect.apply(game, owner, context.target());
        // Counted after the effect, so a spell never counts itself (see Combustion).
        game.onSpellCast(owner);
    }

    @Override
    public SpellCard copy() {
        return new SpellCard(getName(), getManaCost(), getRarity(), getDescription(), effect);
    }

    public Effect getEffect() {
        return effect;
    }

    public boolean requiresTarget() {
        return effect.requiresTarget();
    }
}
