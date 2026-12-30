package tn.enicar.skycourier.ui;

/**
 * Caméra horizontale : suit le coursier en douceur et montre un peu plus de terrain devant lui.
 * Elle garde sa position d'une image à l'autre (le {@link Renderer}, lui, est recréé à chaque image).
 */
final class Camera {

    /** Terrain supplémentaire (px) montré dans la direction du regard. */
    static final double LOOK_AHEAD = 90;
    /** Vitesse (px/s) à laquelle ce décalage change de côté : un demi-tour ne fait pas pivoter la vue d'un coup. */
    private static final double PAN_SPEED = 150;
    /** Raideur du suivi (1/s) : plus grand = caméra plus rigide. */
    private static final double STIFFNESS = 6;
    /** Au-delà de cet écart (nouveau niveau, réapparition lointaine), la caméra saute sans glisser. */
    static final double SNAP_DISTANCE = 600;

    private double x = Double.NaN;
    private double lookAhead;
    private double lastTime;

    /**
     * @param time horloge de jeu (s) : figée en pause, remise à zéro à chaque nouvelle partie
     * @return bord gauche de la vue pour cette image, entre 0 et {@code maxX}
     */
    double follow(double playerCenterX, int facing, double time, double viewWidth, double maxX) {
        double dt = time - lastTime;
        lastTime = time;
        double side = facing * LOOK_AHEAD;
        boolean cut = Double.isNaN(x) || dt < 0
                || Math.abs(clamp(playerCenterX + side - viewWidth / 2, maxX) - x) > SNAP_DISTANCE;
        if (cut) {
            lookAhead = side;
            x = clamp(playerCenterX + lookAhead - viewWidth / 2, maxX);
        } else {
            double step = PAN_SPEED * dt;
            lookAhead += Math.max(-step, Math.min(side - lookAhead, step));
            double target = clamp(playerCenterX + lookAhead - viewWidth / 2, maxX);
            x += (target - x) * (1 - Math.exp(-STIFFNESS * dt)); // lissage indépendant de la cadence
        }
        return x;
    }

    private static double clamp(double value, double max) {
        return Math.max(0, Math.min(value, max));
    }
}
