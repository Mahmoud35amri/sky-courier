package tn.enicar.skycourier.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import tn.enicar.skycourier.player.Player;

class CameraTest {

    private static final double VIEW = 960;
    private static final double MAX = 2000;

    @Test
    void snapsFirstThenGlidesTowardsTheLookAheadTarget() {
        Camera camera = new Camera();
        double start = camera.follow(1000, 1, 0, VIEW, MAX);
        assertEquals(1000 + Camera.LOOK_AHEAD - VIEW / 2, start, 1e-9, "première image : placée directement");

        double turned = camera.follow(1000, -1, 1 / 60.0, VIEW, MAX);
        double target = 1000 - Camera.LOOK_AHEAD - VIEW / 2;
        assertTrue(turned < start && turned > target, "demi-tour : la caméra glisse au lieu de sauter");

        assertEquals(turned, camera.follow(1000, -1, 1 / 60.0, VIEW, MAX), 1e-9, "en pause, elle ne bouge pas");

        double settled = 0;
        for (int i = 2; i < 120; i++) {
            settled = camera.follow(1000, -1, i / 60.0, VIEW, MAX);
        }
        assertEquals(target, settled, 0.5, "après 2 s elle a rejoint sa cible");
    }

    @Test
    void turningBackWhileRunningDoesNotWhipTheView() {
        Camera camera = new Camera();
        double dt = 1 / 60.0;
        double player = 1000;
        double previous = camera.follow(player, 1, 0, VIEW, MAX);
        double fastest = 0;
        for (int i = 1; i <= 240; i++) {
            int facing = i <= 120 ? 1 : -1; // 2 s vers la droite, puis demi-tour
            player += facing * Player.RUN_SPEED * dt;
            double x = camera.follow(player, facing, i * dt, VIEW, MAX);
            fastest = Math.max(fastest, Math.abs(x - previous) / dt);
            previous = x;
        }
        assertTrue(fastest < 2 * Player.RUN_SPEED, "vitesse maximale de la caméra : " + Math.round(fastest) + " px/s");
    }

    @Test
    void jumpsOnLevelChangeOrNewRunAndStaysInsideTheLevel() {
        Camera camera = new Camera();
        assertEquals(MAX, camera.follow(2900, 1, 10, VIEW, MAX), 1e-9, "bornée au bout du niveau");
        assertEquals(0, camera.follow(100, 1, 10 + 1 / 60.0, VIEW, MAX), 1e-9, "nouveau niveau : saut direct au début");
        camera.follow(1500, 1, 20, VIEW, MAX);
        double target = 1700 + Camera.LOOK_AHEAD - VIEW / 2;
        assertEquals(target, camera.follow(1700, 1, 0, VIEW, MAX), 1e-9, "nouvelle partie (horloge à zéro) : saut direct");
    }
}
