package tn.enicar.skycourier.platform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.KeyEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.enicar.skycourier.core.Input;
import tn.enicar.skycourier.enemy.HoverStrategy;
import tn.enicar.skycourier.player.Player;
import tn.enicar.skycourier.world.Level;

class DynamicPlatformTest {

    private static final double DT = 1 / 60.0;
    private static final double TOP = 160;

    private Level level;
    private Player player;
    private final Input input = new Input();

    /** Ciel vide de 40 x 12 tuiles : seule la plate-forme ajoutée peut porter le coursier. */
    @BeforeEach
    void setUp() {
        level = new Level(1, "Test", new boolean[12][40], 0, 0);
        player = new Player();
    }

    private void frames(int count) {
        for (int i = 0; i < count; i++) {
            player.update(DT, input);
            level.update(DT);
            input.endFrame();
        }
    }

    @Test
    void movingPlatformReusesAnEnemyStrategyAndCarriesTheCourier() {
        MovingPlatform platform = new MovingPlatform(256, TOP, 96, new HoverStrategy(96, 60, 0));
        level.getDynamicPlatforms().add(platform);
        player.enterWorld(level, 300, TOP - 10);
        frames(10);
        assertTrue(player.isOnGround(), "posé sur la plate-forme");

        double platformStart = platform.getX();
        double playerStart = player.getX();
        frames(60);

        assertTrue(player.isOnGround(), "toujours dessus");
        assertTrue(Math.abs(platform.getX() - platformStart) > 30, "la plate-forme a bougé");
        assertEquals(platform.getX() - platformStart, player.getX() - playerStart, 2.0, "le coursier suit la plate-forme");
        assertEquals(TOP, player.getBottom(), 0.1);
    }

    @Test
    void crumblingPlatformGivesWayThenRebuilds() {
        CrumblingPlatform slab = new CrumblingPlatform(256, TOP, 96);
        level.getDynamicPlatforms().add(slab);
        player.enterWorld(level, 300, TOP - 10);
        frames(10);
        assertTrue(player.isOnGround());
        assertEquals(CrumblingPlatform.Phase.SHAKING, slab.getPhase(), "elle tremble dès qu'on s'y pose");

        frames((int) (CrumblingPlatform.SHAKE_TIME / DT) + 5);
        assertFalse(slab.isSolid(), "effondrée");
        assertFalse(player.isOnGround(), "le coursier tombe");
        assertTrue(player.getBottom() > TOP + 1);

        frames((int) (CrumblingPlatform.REBUILD_TIME / DT) + 5);
        assertTrue(slab.isSolid(), "reformée");
    }

    @Test
    void platformsCanBeCrossedFromBelow() {
        level.getDynamicPlatforms().add(new MovingPlatform(256, TOP, 96, new HoverStrategy(0, 0, 0))); // immobile
        player.enterWorld(level, 300, TOP + 60); // juste sous la plate-forme : saut à travers
        input.keyDown(KeyEvent.VK_SPACE);
        player.update(DT, input);
        player.jump();
        frames(80);

        assertTrue(player.isOnGround(), "il a traversé par-dessous puis s'est posé dessus");
        assertEquals(TOP, player.getBottom(), 0.1);
    }
}
