package tn.enicar.skycourier.enemy;

import tn.enicar.skycourier.world.Mobile;
import tn.enicar.skycourier.world.World;

/**
 * Stratégie concrète : ne bouge pas (ennemi assommé).
 */
public final class StillStrategy implements MovementStrategy {

    @Override
    public void move(Mobile body, World world, double dt) {
        // immobile
    }
}
