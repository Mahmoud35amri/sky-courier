package tn.enicar.skycourier.enemy;

import tn.enicar.skycourier.world.Mobile;
import tn.enicar.skycourier.world.World;

/**
 * Stratégie concrète : suit le joueur horizontalement à altitude fixe, sans quitter une zone
 * ({@code minX..maxX}). Utilisée par le Warden quand il vise.
 */
public final class TrackStrategy implements MovementStrategy {

    private final double speed;
    private final double altitude;
    private final double minX;
    private final double maxX;

    /**
     * @param speed    vitesse horizontale (px/s) ; il remonte deux fois plus vite
     * @param altitude ordonnée (px) du haut du corps en vol
     */
    public TrackStrategy(double speed, double altitude, double minX, double maxX) {
        this.speed = speed;
        this.altitude = altitude;
        this.minX = minX;
        this.maxX = maxX;
    }

    @Override
    public void move(Mobile body, World world, double dt) {
        double gap = world.getPlayerBounds().map(p -> p.getCenterX() - body.getCenterX()).orElse(0.0);
        double nextX = clamp(body.getX() + clamp(gap, -speed * dt, speed * dt), minX, maxX);
        double climb = clamp(altitude - body.getY(), -2 * speed * dt, 2 * speed * dt);
        body.moveBy(nextX - body.getX(), climb);
    }

    private static double clamp(double value, double low, double high) {
        return Math.max(low, Math.min(high, value));
    }
}
