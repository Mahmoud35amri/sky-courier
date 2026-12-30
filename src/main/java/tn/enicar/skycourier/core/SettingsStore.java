package tn.enicar.skycourier.core;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Lit et écrit les {@link Settings} dans un fichier {@code .properties}. Une valeur absente ou
 * invalide reprend sa valeur par défaut : un fichier abîmé n'empêche jamais le jeu de démarrer.
 */
public final class SettingsStore {

    /** Propriété système qui redirige le fichier (utilisée par les tests). */
    public static final String FILE_PROPERTY = "skycourier.settings";

    private static final String SOUND = "sound";
    private static final String VOLUME = "volume";
    private static final String FULLSCREEN = "fullscreen";
    private static final String FPS_LIMIT = "fpsLimit";
    private static final String GPU = "gpu";

    private final GameLogger log = GameLogger.getInstance();
    private final Path file;

    public SettingsStore(Path file) {
        this.file = Objects.requireNonNull(file, "file");
    }

    /** Fichier par défaut : {@code ~/.sky-courier/settings.properties}, sauf si {@link #FILE_PROPERTY} est défini. */
    public static SettingsStore fromSystemProperties() {
        return new SettingsStore(UserFiles.resolve(FILE_PROPERTY, "settings.properties"));
    }

    public Settings load() {
        if (!Files.exists(file)) {
            return Settings.DEFAULT;
        }
        Properties values = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            values.load(reader);
        } catch (IOException | RuntimeException e) {
            log.info("Settings file " + file + " unreadable, using defaults (" + e.getMessage() + ")");
            return Settings.DEFAULT;
        }
        Settings defaults = Settings.DEFAULT;
        return new Settings(
                readBoolean(values, SOUND, defaults.sound()),
                readInt(values, VOLUME, defaults.volume()),
                readBoolean(values, FULLSCREEN, defaults.fullscreen()),
                readInt(values, FPS_LIMIT, defaults.fpsLimit()),
                readBoolean(values, GPU, defaults.gpu()));
    }

    public void save(Settings settings) {
        Properties values = new Properties();
        values.setProperty(SOUND, Boolean.toString(settings.sound()));
        values.setProperty(VOLUME, Integer.toString(settings.volume()));
        values.setProperty(FULLSCREEN, Boolean.toString(settings.fullscreen()));
        values.setProperty(FPS_LIMIT, Integer.toString(settings.fpsLimit()));
        values.setProperty(GPU, Boolean.toString(settings.gpu()));
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                values.store(writer, "Sky Courier - réglages");
            }
        } catch (IOException | RuntimeException e) {
            log.error("Could not save settings to " + file, e);
        }
    }

    private static boolean readBoolean(Properties values, String key, boolean fallback) {
        String raw = values.getProperty(key, "").strip();
        if (raw.equalsIgnoreCase("true") || raw.equalsIgnoreCase("false")) {
            return Boolean.parseBoolean(raw);
        }
        return fallback;
    }

    private static int readInt(Properties values, String key, int fallback) {
        try {
            return Integer.parseInt(values.getProperty(key, "").strip());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
