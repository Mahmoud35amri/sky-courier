package tn.enicar.skycourier.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HighScoreTest {

    @TempDir
    Path dir;

    @Test
    void recordIsKeptBetweenSessions() {
        Path file = dir.resolve("sub/highscore.txt");
        HighScore first = new HighScore(file);
        assertEquals(0, first.best(), "pas encore de fichier");

        assertTrue(first.submit(3400));
        assertFalse(first.submit(1200), "un score plus bas ne remplace pas le record");

        assertEquals(3400, new HighScore(file).best(), "relu par une nouvelle session");
    }

    @Test
    void unreadableFileCountsAsZero() throws Exception {
        Path file = dir.resolve("highscore.txt");
        Files.writeString(file, "not a number");
        assertEquals(0, new HighScore(file).best());

        Files.writeString(file, "-50");
        assertEquals(0, new HighScore(file).best());
    }
}
