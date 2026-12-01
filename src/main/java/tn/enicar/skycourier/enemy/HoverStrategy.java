package tn.enicar.skycourier.enemy;

import tn.enicar.skycourier.world.World;

/**
 * Stratégie concrète : vol stationnaire en ondulant, avec des allers-retours autour du point
 * où la stratégie a été attribuée.
 */
public final class HoverStrategy implements MovementStrategy {

    private static final double WAVE_SPEED = 2.5;

    private final double range;
    private final double speed;
    private final double amplitude;
    private double originX = Double.NaN;
    private double originY;
    private double elapsed;
    private int direction = 1;

    /**
     * @param range     distance horizontale maximale depuis l'origine (px)
     * @param speed     vitesse horizontale (px/s)
     * @param amplitude amplitude de l'ondulation verticale (px)
     */
    public HoverStrategy(double range, double speed, double amplitude) {
        this.range = range;
        this.speed = speed;
        this.amplitude = amplitude;
    }

    @Override
    public void move(Enemy enemy, World world, double dt) {
        if (Double.isNaN(originX)) {
            originX = enemy.getX();
            originY = enemy.getY();
        }
        elapsed += dt;
        double step = direction * speed * dt;
        double nextX = enemy.getX() + step;
        if (Math.abs(nextX - originX) > range
                || world.overlapsSolid(nextX, enemy.getY(), enemy.getWidth(), enemy.getHeight())) {
            direction = -direction;
            step = 0;
        }
        double targetY = originY + Math.sin(elapsed * WAVE_SPEED) * amplitude;
        enemy.moveBy(step, targetY - enemy.getY());
    }
}
