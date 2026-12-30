package tn.enicar.skycourier.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsTest {

    @TempDir
    Path dir;

    @Test
    void volumeStaysWithinBoundsAndSnapsToSteps() {
        assertEquals(0, Settings.DEFAULT.withVolume(-30).volume());
        assertEquals(100, Settings.DEFAULT.withVolume(140).volume());
        assertEquals(70, Settings.DEFAULT.withVolume(73).volume());
        assertEquals(80, Settings.DEFAULT.volume(), "l'original n'est pas modifié");
    }

    @Test
    void settingsAreKeptBetweenSessions() {
        SettingsStore store = new SettingsStore(dir.resolve("sub/settings.properties"));
        assertEquals(Settings.DEFAULT, store.load(), "pas encore de fichier");

        Settings mine = new Settings(false, 30, true, Settings.UNLIMITED, false);
        store.save(mine);

        assertEquals(mine, new SettingsStore(dir.resolve("sub/settings.properties")).load());
    }

    @Test
    void invalidValuesFallBackToDefaults() throws Exception {
        Path file = dir.resolve("settings.properties");
        Files.writeString(file, "sound=maybe\nvolume=loud\nfullscreen=true\nfpsLimit=75\n");

        Settings loaded = new SettingsStore(file).load();

        assertTrue(loaded.sound(), "valeur invalide : défaut");
        assertEquals(Settings.DEFAULT.volume(), loaded.volume());
        assertTrue(loaded.fullscreen(), "valeur valide conservée");
        assertFalse(Settings.DEFAULT.fullscreen());
        assertEquals(60, loaded.fpsLimit(), "limite non proposée : défaut");
    }

    @Test
    void fpsLimitStepsThroughTheChoicesAndStopsAtTheEnds() {
        assertEquals(120, Settings.DEFAULT.stepFpsLimit(1).fpsLimit());
        assertEquals(30, Settings.DEFAULT.stepFpsLimit(-1).stepFpsLimit(-1).fpsLimit(), "pas en dessous de 30");
        Settings top = Settings.DEFAULT;
        for (int i = 0; i < 10; i++) {
            top = top.stepFpsLimit(1);
        }
        assertEquals(Settings.UNLIMITED, top.fpsLimit(), "« illimité » est le dernier choix");
    }
}
