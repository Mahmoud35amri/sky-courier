package tn.enicar.skycourier.boss;

import tn.enicar.skycourier.enemy.StillStrategy;
import tn.enicar.skycourier.world.World;

/**
 * Assommé au sol : le seul moment où le boss peut être écrasé ou abattu, et où son contact
 * est sans danger.
 */
final class StunnedPhase implements WardenPhase {

    static final double STUN_TIME = 1.8;

    private double elapsed;

    @Override
    public String name() {
        return "STUNNED";
    }

    @Override
    public void enter(Warden warden) {
        warden.setStrategy(new StillStrategy(), "stunned");
    }

    @Override
    public void update(Warden warden, World world, double dt) {
        elapsed += dt;
        if (elapsed >= STUN_TIME) {
            warden.setPhase(new AimingPhase());
        }
    }

    @Override
    public boolean vulnerable() {
        return true;
    }

    @Override
    public boolean harmful() {
        return false;
    }
}
