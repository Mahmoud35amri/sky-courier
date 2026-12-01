package tn.enicar.skycourier.logging;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GameLoggerTest {

    private static final String LINE_FORMAT = "^\\[\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}] \\[[A-Z]+] .+$";

    @Test
    void singletonAlwaysReturnsTheSameInstance() {
        assertSame(GameLogger.getInstance(), GameLogger.getInstance());
    }

    @Test
    void writesTracesInTheRequiredFormat() throws Exception {
        GameLogger log = GameLogger.getInstance();
        String marker = UUID.randomUUID().toString();
        log.state("Player", "IDLE", "RUNNING " + marker);
        log.decorator("Shield applied to Player " + marker);

        assertNotNull(log.getLogFile(), "le fichier de log doit être ouvert");
        List<String> lines = Files.readAllLines(log.getLogFile(), StandardCharsets.UTF_8).stream()
                .filter(l -> l.contains(marker))
                .toList();

        assertTrue(lines.size() == 2, "deux traces attendues : " + lines);
        assertTrue(lines.get(0).matches(LINE_FORMAT), lines.get(0));
        assertTrue(lines.get(0).contains("[STATE] Player: IDLE -> RUNNING"), lines.get(0));
        assertTrue(lines.get(1).contains("[DECORATOR] Shield applied to Player"), lines.get(1));
    }
}
