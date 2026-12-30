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

    /** Sol plat à y = 320, qui s'arrête au bord {@code ledgeX} (infini par défaut). */
    private static final class Flatland implements World {
        final List<Projectile> projectiles = new ArrayList<>();
        double ledgeX = Double.MAX_VALUE;

        @Override
        public boolean overlapsSolid(double x, double y, double width, double height) {
            return y + height > FLOOR_Y && x < ledgeX;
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
    void jumpHeightAndGroundContactDoNotDependOnTheFrameRate() {
        double expected = Player.JUMP_VELOCITY * Player.JUMP_VELOCITY / (2 * Player.GRAVITY);
        for (int fps : new int[] {30, 60, 144, 1000}) {
            setUp();
            double floor = player.getY();
            double top = floor;
            input.keyDown(KeyEvent.VK_SPACE);
            for (int i = 0; i == 0 || !player.isOnGround() && i < 5 * fps; i++) {
                player.update(1.0 / fps, input);
                input.endFrame();
                top = Math.min(top, player.getY());
            }
            input.keyUp(KeyEvent.VK_SPACE);
            assertEquals(expected, floor - top, 0.5, "hauteur du saut à " + fps + " i/s");
            for (int i = 0; i < fps / 2; i++) {
                player.update(1.0 / fps, input);
                input.endFrame();
                assertTrue(player.isOnGround(), "le sol tient à chaque image à " + fps + " i/s");
            }
        }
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

    /** Court jusqu'au bord du toit et renvoie dès que le coursier ne touche plus le sol. */
    private void runOffTheLedge() {
        world.ledgeX = 200;
        input.keyDown(KeyEvent.VK_RIGHT);
        for (int i = 0; i < 120 && player.isOnGround(); i++) {
            frames(1);
        }
        assertEquals("JUMPING", state(), "a quitté le bord du toit");
        assertTrue(player.getVelocityY() >= 0, "chute, pas de saut");
    }

    @Test
    void coyoteTimeAllowsAJumpJustAfterLeavingTheLedge() {
        runOffTheLedge();
        frames(2);
        input.keyDown(KeyEvent.VK_SPACE);
        frames(1);
        assertTrue(player.getVelocityY() < 0, "saut accepté juste après le bord");
    }

    @Test
    void noJumpOnceCoyoteTimeHasExpired() {
        runOffTheLedge();
        frames((int) (Player.COYOTE_TIME / DT) + 2);
        input.keyDown(KeyEvent.VK_SPACE);
        frames(1);
        assertTrue(player.getVelocityY() > 0, "trop tard : pas de saut en l'air");
    }

    @Test
    void jumpPressedJustBeforeLandingIsBuffered() {
        input.keyDown(KeyEvent.VK_SPACE);
        frames(1);
        while (player.getVelocityY() <= 0 || player.getBottom() < FLOOR_Y - 12) {
            frames(1);
        }
        assertFalse(player.isOnGround(), "encore en l'air");
        input.keyUp(KeyEvent.VK_SPACE);
        input.keyDown(KeyEvent.VK_SPACE);
        frames(6);
        assertEquals("JUMPING", state());
        assertTrue(player.getVelocityY() < 0, "le saut retenu part à l'atterrissage");
    }

    /** Saute, attend l'apex, puis appuie à nouveau sur saut en l'air. */
    private void jumpThenPressAgainInTheAir() {
        input.keyDown(KeyEvent.VK_SPACE);
        frames(20);
        assertTrue(player.getVelocityY() > -100 && !player.isOnGround(), "près de l'apex");
        input.keyUp(KeyEvent.VK_SPACE);
        frames(1);
        input.keyDown(KeyEvent.VK_SPACE);
        frames(1);
    }

    @Test
    void doubleJumpGivesExactlyOneAirJump() {
        player.applyPowerUp(PowerUpType.DOUBLE_JUMP, 0);
        jumpThenPressAgainInTheAir();
        assertTrue(player.getVelocityY() < -600, "second saut en l'air");

        input.keyUp(KeyEvent.VK_SPACE);
        frames(10);
        input.keyDown(KeyEvent.VK_SPACE);
        frames(1);
        assertTrue(player.getVelocityY() > -600, "pas de troisième saut");
    }

    @Test
    void noAirJumpWithoutTheDecorator() {
        jumpThenPressAgainInTheAir();
        assertTrue(player.getVelocityY() > -100, "sans DoubleJump : pas de saut en l'air");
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
