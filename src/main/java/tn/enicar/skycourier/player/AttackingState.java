package tn.enicar.skycourier.player;

import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Input;

/**
 * Le coursier tire avec son Blaster. Accessible seulement si le décorateur Blaster est actif.
 */
public final class AttackingState implements PlayerState {

    /** Durée de l'animation de tir, en secondes. */
    public static final double DURATION = 0.25;

    private double remaining = DURATION;

    @Override
    public String name() {
        return "ATTACKING";
    }

    @Override
    public void enter(Player player) {
        player.fire();
    }

    @Override
    public void handleInput(Player player, Input input) {
        player.run(input.horizontal());
        if (input.wasPressed(Action.JUMP) && player.isOnGround()) {
            player.jump();
        }
    }

    @Override
    public void update(Player player, double dt) {
        player.applyPhysics(dt);
        remaining -= dt;
        if (remaining <= 0) {
            if (!player.isOnGround()) {
                player.setState(new JumpingState());
            } else {
                player.setState(player.isMoving() ? new RunningState() : new IdleState());
            }
        }
    }
}
