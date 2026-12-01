package tn.enicar.skycourier.enemy;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.geom.Rectangle2D;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import tn.enicar.skycourier.world.Projectile;
import tn.enicar.skycourier.world.World;

class StrategyTest {

    /** Monde vide (aucun décor) avec un joueur déplaçable. */
    private static final class OpenSky implements World {
        Rectangle2D player;

        @Override
        public boolean overlapsSolid(double x, double y, double width, double height) {
            return false;
        }

        @Override
        public Optional<Rectangle2D> getPlayerBounds() {
            return Optional.ofNullable(player);
        }

        @Override
        public void spawn(Projectile projectile) {
        }
    }

    @Test
    void hunterSwitchesStrategyWhenThePlayerComesCloseAndLeaves() {
        OpenSky world = new OpenSky();
        Hunter hunter = new Hunter(500, 100, Hunter.idleStrategy());

        world.player = new Rectangle2D.Double(2000, 100, 24, 30);
        hunter.update(0.1, world);
        assertInstanceOf(HoverStrategy.class, hunter.getStrategy(), "joueur loin : vol stationnaire");

        world.player = new Rectangle2D.Double(650, 100, 24, 30);
        double before = hunter.getCenterX();
        hunter.update(0.1, world);
        assertInstanceOf(ChaseStrategy.class, hunter.getStrategy(), "joueur proche : poursuite");
        assertTrue(hunter.getCenterX() > before, "le Hunter se rapproche du joueur");

        world.player = null; // joueur mort
        hunter.update(0.1, world);
        assertInstanceOf(HoverStrategy.class, hunter.getStrategy(), "plus de cible : retour au vol stationnaire");
    }

    @Test
    void sameEnemyMovesDifferentlyWithAnotherStrategy() {
        OpenSky world = new OpenSky();
        world.player = new Rectangle2D.Double(0, 0, 24, 30);
        Drone chaser = new Drone(300, 300, new ChaseStrategy(100));

        chaser.update(1.0, world);

        assertTrue(chaser.getX() < 300 && chaser.getY() < 300, "la stratégie de poursuite le dirige vers le joueur");
    }
}
