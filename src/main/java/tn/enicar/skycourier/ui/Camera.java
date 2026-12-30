package tn.enicar.skycourier.ui;

/**
 * Caméra horizontale : suit le coursier en douceur et montre un peu plus de terrain devant lui.
 * Elle garde sa position d'une image à l'autre (le {@link Renderer}, lui, est recréé à chaque image).
 */
final class Camera {

    /** Terrain supplémentaire (px) montré dans la direction du regard. */
    static final double LOOK_AHEAD = 90;
    /** Raideur du suivi (1/s) : plus grand = caméra plus rigide. */
    private static final double STIFFNESS = 6;
    /** Au-delà de cet écart (nouveau niveau, réapparition lointaine), la caméra saute sans glisser. */
    static final double SNAP_DISTANCE = 600;

    private double x = Double.NaN;
    private double lastTime;

    /**
     * @param time horloge de jeu (s) : figée en pause, remise à zéro à chaque nouvelle partie
     * @return bord gauche de la vue pour cette image, entre 0 et {@code maxX}
     */
    double follow(double playerCenterX, int facing, double time, double viewWidth, double maxX) {
        double target = Math.max(0, Math.min(playerCenterX + facing * LOOK_AHEAD - viewWidth / 2, maxX));
        double dt = time - lastTime;
        lastTime = time;
        if (Double.isNaN(x) || dt < 0 || Math.abs(target - x) > SNAP_DISTANCE) {
            x = target;
        } else {
            x += (target - x) * (1 - Math.exp(-STIFFNESS * dt)); // lissage indépendant de la cadence
        }
        return x;
    }
}
