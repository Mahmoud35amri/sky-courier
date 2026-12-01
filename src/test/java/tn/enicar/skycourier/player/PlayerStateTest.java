package tn.enicar.skycourier.player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.KeyEvent;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.enicar.skycourier.core.Input;
import tn.enicar.skycourier.powerup.PowerUpType;
import tn.enicar.skycourier.world.Projectile;
import tn.enicar.skycourier.world.World;

class PlayerStateTest {

    private static final double DT = 1 / 60.0;
    private static final double FLOOR_Y = 320;

    /** Sol plat infini à y = 320. */
    private static final class Flatland implements World {
        final List<Projectile> projectiles = new ArrayList<>();

        @Override
        public boolean overlapsSolid(double x, double y, double width, double height) {
            return y + height > FLOOR_Y;
        }

        @Override
        public Optional<Rectangle2D> getPlayerBounds() {
            return Optional.empty();
        }

        @Override
        public void spawn(Projectile projectile) {
            projectiles.add(projectile);
        }
    }

    private Flatland world;
    private Player player;
    private Input input;

    @BeforeEach
    void setUp() {
        world = new Flatland();
        player = new Player();
        input = new Input();
        player.enterWorld(world, 100, FLOOR_Y);
        frames(5);
    }

    private void frames(int count) {
        for (int i = 0; i < count; i++) {
            player.update(DT, input);
            input.endFrame();
        }
    }

    private String state() {
        return player.getState().name();
    }

    @Test
    void idleRunJumpAndLandCycle() {
        assertEquals("IDLE", state());
        assertTrue(player.isOnGround());

        input.keyDown(KeyEvent.VK_RIGHT);
        frames(10);
        assertEquals("RUNNING", state());
        assertTrue(player.getX() > 100 - Player.WIDTH / 2);

        input.keyDown(KeyEvent.VK_SPACE);
        frames(1);
        assertEquals("JUMPING", state());
        assertTrue(player.getVelocityY() < 0);

        frames(60);
        assertEquals("RUNNING", state(), "atterrit en courant (droite maintenue)");

        input.keyUp(KeyEvent.VK_SPACE);
        input.keyUp(KeyEvent.VK_RIGHT);
        frames(1);
        assertEquals("IDLE", state());
    }

    @Test
    void attackingRequiresTheBlasterDecorator() {
        input.keyDown(KeyEvent.VK_X);
        frames(1);
        assertEquals("IDLE", state(), "sans Blaster, pas d'attaque");
        input.keyUp(KeyEvent.VK_X);

        player.applyPowerUp(PowerUpType.BLASTER, 0);
        input.keyDown(KeyEvent.VK_X);
        frames(1);
        assertEquals("ATTACKING", state());
        assertEquals(1, world.projectiles.size(), "un projectile est créé");

        input.keyUp(KeyEvent.VK_X);
        frames((int) (AttackingState.DURATION / DT) + 2);
        assertEquals("IDLE", state());
    }

    @Test
    void speedBoostMakesTheCourierFaster() {
        input.keyDown(KeyEvent.VK_RIGHT);
        frames(1);
        double normal = player.getVelocityX();

        player.applyPowerUp(PowerUpType.SPEED_BOOST, 0);
        frames(1);

        assertEquals(normal * 1.6, player.getVelocityX(), 1e-9);
    }

    @Test
    void shieldAbsorbsAHitThenTheNextHitKills() {
        player.applyPowerUp(PowerUpType.SHIELD, 0);

        assertFalse(player.takeHit("Crawler#1"), "le bouclier absorbe");
        assertFalse(player.isDead());
        assertFalse(player.getAbilities().hasShield());

        frames((int) (Player.HIT_GRACE / DT) + 2);
        assertTrue(player.takeHit("Crawler#1"), "sans bouclier : une vie perdue");
        assertEquals("DEAD", state());

        frames((int) (DeadState.DURATION / DT) + 2);
        assertTrue(player.isRespawnReady());

        player.respawnAt(100, FLOOR_Y);
        assertEquals("IDLE", state());
        assertTrue(player.isInvulnerable());
    }
}
