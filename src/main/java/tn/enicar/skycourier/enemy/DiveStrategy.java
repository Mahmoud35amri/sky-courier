package tn.enicar.skycourier.enemy;

import tn.enicar.skycourier.world.Mobile;
import tn.enicar.skycourier.world.World;

/**
 * Stratégie concrète : chute verticale rapide, arrêtée net par le premier sol rencontré.
 */
public final class DiveStrategy implements MovementStrategy {

    private final double speed;

    public DiveStrategy(double speed) {
        this.speed = speed;
    }

    @Override
    public void move(Mobile body, World world, double dt) {
        double step = speed * dt;
        double room = 0;
        while (room < step && !world.overlapsSolid(body.getX(), body.getY() + body.getHeight() + room, body.getWidth(), 1)) {
            room++;
        }
        body.moveBy(0, Math.min(room, step));
    }
}
