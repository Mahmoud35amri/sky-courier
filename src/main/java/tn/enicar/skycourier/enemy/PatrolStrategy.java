package tn.enicar.skycourier.enemy;

import tn.enicar.skycourier.world.Mobile;
import tn.enicar.skycourier.world.World;

/**
 * Stratégie concrète : marche au sol et fait demi-tour devant un mur ou au bord du toit.
 */
public final class PatrolStrategy implements MovementStrategy {

    private final double speed;
    private int direction = -1;

    public PatrolStrategy(double speed) {
        this.speed = speed;
    }

    @Override
    public void move(Mobile body, World world, double dt) {
        double step = direction * speed * dt;
        double nextX = body.getX() + step;
        boolean wallAhead = world.overlapsSolid(nextX, body.getY(), body.getWidth(), body.getHeight() - 2);
        double footX = direction > 0 ? nextX + body.getWidth() - 1 : nextX;
        boolean groundAhead = world.overlapsSolid(footX, body.getY() + body.getHeight() + 1, 1, 2);
        if (wallAhead || !groundAhead) {
            direction = -direction;
        } else {
            body.moveBy(step, 0);
        }
    }
}
