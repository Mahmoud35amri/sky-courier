package tn.enicar.skycourier.boss;

import tn.enicar.skycourier.enemy.DiveStrategy;
import tn.enicar.skycourier.event.GameEvent;
import tn.enicar.skycourier.world.World;

/**
 * Le boss plonge à la verticale ; en touchant le sol, il fait trembler l'écran et reste assommé.
 */
final class SlamPhase implements WardenPhase {

    static final double SLAM_SPEED = 650;
    /** Sécurité : s'il ne trouve pas de sol, il abandonne le plongeon. */
    private static final double MAX_DROP = 600;

    @Override
    public String name() {
        return "SLAM";
    }

    @Override
    public void enter(Warden warden) {
        warden.setStrategy(new DiveStrategy(SLAM_SPEED), "slam");
    }

    @Override
    public void update(Warden warden, World world, double dt) {
        double bottom = warden.getY() + warden.getHeight();
        if (world.overlapsSolid(warden.getX(), bottom, warden.getWidth(), 1)) {
            world.publish(GameEvent.at(GameEvent.Type.BOSS_SLAM, warden.getCenterX(), bottom));
            warden.setPhase(new StunnedPhase());
        } else if (warden.getY() > warden.getHomeY() + MAX_DROP) {
            warden.setPhase(new AimingPhase());
        }
    }
}
