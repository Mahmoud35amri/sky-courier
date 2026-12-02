package tn.enicar.skycourier.boss;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.enicar.skycourier.event.EventBus;
import tn.enicar.skycourier.event.GameEvent;
import tn.enicar.skycourier.world.ExitGate;
import tn.enicar.skycourier.world.Level;

class WardenTest {

    private static final double DT = 1 / 60.0;
    private static final int ROWS = 12;
    private static final int GROUND_ROW = 10;

    private Level level;
    private Warden warden;
    private final List<GameEvent.Type> events = new ArrayList<>();

    /** Arène plate de 40 tuiles, sol en ligne 10, coursier immobile sous le boss. */
    @BeforeEach
    void setUp() {
        boolean[][] solid = new boolean[ROWS][40];
        for (int row = GROUND_ROW; row < ROWS; row++) {
            java.util.Arrays.fill(solid[row], true);
        }
        level = new Level(1, "Arena", solid, 64, GROUND_ROW * Level.TILE);
        EventBus bus = new EventBus();
        bus.subscribe(e -> events.add(e.type()));
        level.connectEvents(bus);
        warden = new Warden(600, 100);
        level.getEnemies().add(warden);
        ExitGate exit = new ExitGate(1200, GROUND_ROW * Level.TILE - ExitGate.HEIGHT);
        level.setExit(exit);
        exit.guardedBy(warden);
        level.trackPlayer(() -> Optional.of(new Rectangle2D.Double(640, GROUND_ROW * Level.TILE - 30, 22, 30)));
    }

    private void runUntilPhase(String phase, int maxFrames) {
        for (int i = 0; i < maxFrames && !phase.equals(warden.getPhaseName()); i++) {
            level.update(DT);
        }
        assertEquals(phase, warden.getPhaseName());
    }

    @Test
    void aimsThenSlamsThenStaysStunnedOnTheGround() {
        assertEquals("AIMING", warden.getPhaseName());
        assertFalse(warden.isVulnerable());

        runUntilPhase("SLAM", 300);
        runUntilPhase("STUNNED", 120);
        assertTrue(events.contains(GameEvent.Type.BOSS_SLAM), "le plongeon est publié");
        assertEquals(GROUND_ROW * Level.TILE, warden.getY() + warden.getHeight(), 1.0, "posé sur le sol");
        assertTrue(warden.isVulnerable() && warden.isStompable());
        assertFalse(warden.isHarmful(), "assommé : contact sans danger");

        runUntilPhase("AIMING", 200);
    }

    @Test
    void onlyStunnedHitsCountAndThreeDestroyIt() {
        assertFalse(warden.takeHit("shot"), "en vol : coup sans effet");
        assertEquals(Warden.MAX_HP, warden.getHp());

        for (int hit = 1; hit <= Warden.MAX_HP; hit++) {
            runUntilPhase("STUNNED", 600);
            boolean destroyed = warden.takeHit("stomped");
            assertEquals(hit == Warden.MAX_HP, destroyed);
            assertEquals(Warden.MAX_HP - hit, warden.getHp());
        }
        assertFalse(warden.isAlive());
    }

    @Test
    void exitStaysLockedUntilTheWardenFalls() {
        Rectangle2D atExit = new Rectangle2D.Double(1205, GROUND_ROW * Level.TILE - 30, 22, 30);
        level.update(DT);
        assertTrue(level.getExit().isLocked());
        assertFalse(level.isExitReachedBy(atExit), "verrouillée");

        warden.destroy("test");
        level.update(DT);

        assertFalse(level.getExit().isLocked());
        assertTrue(level.isExitReachedBy(atExit));
        assertTrue(events.contains(GameEvent.Type.EXIT_OPENED));
    }
}
