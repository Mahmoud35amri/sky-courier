package tn.enicar.skycourier.player;

import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Input;

/**
 * Le coursier est en l'air (saut ou chute). Relâcher la touche de saut écourte le saut.
 */
public final class JumpingState implements PlayerState {

    @Override
    public String name() {
        return "JUMPING";
    }

    @Override
    public void handleInput(Player player, Input input) {
        if (input.wasPressed(Action.FIRE) && player.canFire()) {
            player.setState(new AttackingState());
            return;
        }
        if (player.wantsJump() && player.canJump()) {
            player.jump(); // coyote time (bord du toit) ou saut en l'air (DoubleJump)
        }
        player.run(input.horizontal()); // contrôle en l'air
        if (!input.isHeld(Action.JUMP)) {
            player.cutJump();
        }
    }

    @Override
    public void update(Player player, double dt) {
        player.applyPhysics(dt);
        if (player.isOnGround()) {
            player.setState(player.isMoving() ? new RunningState() : new IdleState());
        }
    }
}
