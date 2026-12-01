package tn.enicar.skycourier.player;

import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Input;

/**
 * Le coursier est immobile au sol.
 */
public final class IdleState implements PlayerState {

    @Override
    public String name() {
        return "IDLE";
    }

    @Override
    public void handleInput(Player player, Input input) {
        if (input.wasPressed(Action.FIRE) && player.canFire()) {
            player.setState(new AttackingState());
        } else if (input.wasPressed(Action.JUMP)) {
            player.jump();
            player.setState(new JumpingState());
        } else if (input.horizontal() != 0) {
            player.run(input.horizontal());
            player.setState(new RunningState());
        } else {
            player.stop();
        }
    }

    @Override
    public void update(Player player, double dt) {
        player.applyPhysics(dt);
        if (!player.isOnGround()) {
            player.setState(new JumpingState());
        }
    }
}
