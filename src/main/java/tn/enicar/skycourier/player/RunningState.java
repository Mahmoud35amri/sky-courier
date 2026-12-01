package tn.enicar.skycourier.player;

import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Input;

/**
 * Le coursier court au sol (vitesse modifiée par les décorateurs, ex. SpeedBoost).
 */
public final class RunningState implements PlayerState {

    @Override
    public String name() {
        return "RUNNING";
    }

    @Override
    public void handleInput(Player player, Input input) {
        if (input.wasPressed(Action.FIRE) && player.canFire()) {
            player.setState(new AttackingState());
        } else if (input.wasPressed(Action.JUMP)) {
            player.jump();
            player.setState(new JumpingState());
        } else if (input.horizontal() == 0) {
            player.stop();
            player.setState(new IdleState());
        } else {
            player.run(input.horizontal());
        }
    }

    @Override
    public void update(Player player, double dt) {
        player.applyPhysics(dt);
        if (!player.isOnGround()) {
            player.setState(new JumpingState()); // a quitté le bord du toit
        }
    }
}
