package tn.enicar.skycourier.boss;

import tn.enicar.skycourier.enemy.TrackStrategy;
import tn.enicar.skycourier.world.World;

/**
 * Le boss remonte à son altitude et suit le coursier ; à la fin de la visée, un faisceau rouge
 * annonce le plongeon. Inoffensif pendant un court instant après être entré dans la phase
 * (le temps que le coursier, rebondissant après un coup, s'écarte).
 */
final class AimingPhase implements WardenPhase {

    /** Durée de visée (s) sans colère ; divisée par {@link Warden#rage()}. */
    static final double AIM_TIME = 2.4;
    static final double WARNING_TIME = 0.7;
    /** Le boss ne compte le temps que si le coursier est à moins de cette distance horizontale. */
    static final double ENGAGE_RANGE = 560;
    private static final double HARMLESS_TIME = 0.8;
    private static final double ALTITUDE_TOLERANCE = 4;

    private double duration = AIM_TIME;
    private double aimed;
    private double age;

    @Override
    public String name() {
        return "AIMING";
    }

    @Override
    public void enter(Warden warden) {
        duration = AIM_TIME / warden.rage();
        warden.setStrategy(new TrackStrategy(Warden.TRACK_SPEED * warden.rage(), warden.getHomeY(),
                warden.getMinX(), warden.getMaxX()), "aiming at the player");
    }

    @Override
    public void update(Warden warden, World world, double dt) {
        age += dt;
        boolean engaged = world.getPlayerBounds()
                .map(p -> Math.abs(p.getCenterX() - warden.getCenterX()) < ENGAGE_RANGE)
                .orElse(false);
        if (engaged) {
            aimed += dt;
        }
        boolean atAltitude = Math.abs(warden.getY() - warden.getHomeY()) < ALTITUDE_TOLERANCE;
        if (aimed >= duration && atAltitude) {
            warden.setPhase(new SlamPhase());
        }
    }

    @Override
    public boolean harmful() {
        return age > HARMLESS_TIME;
    }

    @Override
    public boolean warning() {
        return aimed >= duration - WARNING_TIME;
    }
}
