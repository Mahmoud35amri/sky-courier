package tn.enicar.skycourier.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import org.junit.jupiter.api.Test;

class EffectsTest {

    private static final double DT = 1 / 60.0;

    private static void frames(Effects effects, int count) {
        for (int i = 0; i < count; i++) {
            effects.update(DT, null);
        }
    }

    @Test
    void particlesFadeOutAndShakeSettles() {
        Effects effects = new Effects();
        effects.burst(100, 100, Color.WHITE, 20, 200);
        effects.popup("+100", 100, 100, Color.WHITE);
        effects.shake(1);
        frames(effects, 1);
        assertEquals(21, effects.particleCount());
        assertTrue(Math.abs(effects.shakeX()) + Math.abs(effects.shakeY()) > 0, "l'écran tremble");

        frames(effects, 90);
        assertEquals(0, effects.particleCount(), "tout a disparu après 1,5 s");
        assertEquals(0, effects.shakeX(), 1e-9);
        assertEquals(0L, effects.entities().count(), "les effets ne sont pas des entités du jeu");
    }

    @Test
    void particleCountIsCapped() {
        Effects effects = new Effects();
        for (int i = 0; i < 50; i++) {
            effects.burst(0, 0, Color.WHITE, 20, 100);
        }
        assertTrue(effects.particleCount() <= 400);
    }
}
