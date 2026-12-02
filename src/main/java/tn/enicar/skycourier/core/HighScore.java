package tn.enicar.skycourier.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Meilleur score, conservé d'une session à l'autre dans un petit fichier texte.
 * Un fichier absent ou illisible compte pour 0 : le jeu ne s'arrête jamais à cause du record.
 */
public final class HighScore {

    /** Propriété système qui redirige le fichier (utilisée par les tests). */
    public static final String FILE_PROPERTY = "skycourier.highscore";

    private final GameLogger log = GameLogger.getInstance();
    private final Path file;
    private int best;

    public HighScore(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.best = read();
    }

    /** Fichier par défaut : {@code ~/.sky-courier/highscore.txt}, sauf si {@link #FILE_PROPERTY} est défini. */
    public static HighScore fromSystemProperties() {
        String custom = System.getProperty(FILE_PROPERTY);
        Path file = custom != null
                ? Path.of(custom)
                : Path.of(System.getProperty("user.home"), ".sky-courier", "highscore.txt");
        return new HighScore(file.toAbsolutePath());
    }

    public int best() {
        return best;
    }

    /**
     * Propose le score d'une partie terminée.
     *
     * @return vrai si c'est un nouveau record (il est alors enregistré)
     */
    public boolean submit(int score) {
        if (score <= best) {
            return false;
        }
        best = score;
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, Integer.toString(best), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            log.error("Could not save high score to " + file, e);
        }
        return true;
    }

    private int read() {
        if (!Files.exists(file)) {
            return 0;
        }
        try {
            int value = Integer.parseInt(Files.readString(file, StandardCharsets.UTF_8).strip());
            if (value < 0) {
                throw new NumberFormatException("negative: " + value);
            }
            return value;
        } catch (IOException | RuntimeException e) {
            log.info("High score file " + file + " unreadable, starting from 0 (" + e.getMessage() + ")");
            return 0;
        }
    }
}
