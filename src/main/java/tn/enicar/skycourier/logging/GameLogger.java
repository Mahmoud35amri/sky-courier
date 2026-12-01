package tn.enicar.skycourier.logging;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.FileHandler;
import java.util.logging.Formatter;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.StreamHandler;

/**
 * Système de traçabilité du jeu — patron <b>Singleton</b>.
 * <p>
 * Une seule instance écrit toutes les traces dans {@code logs/game.log} (mode ajout) et les
 * recopie sur la console, au format :
 * <pre>[2024-12-15 14:23:45] [STATE] Game: MENU -&gt; PLAYING</pre>
 * L'instance est créée paresseusement et de façon thread-safe grâce à l'idiome
 * « initialization-on-demand holder » : la classe {@code Holder} n'est chargée qu'au premier
 * appel de {@link #getInstance()}.
 */
public final class GameLogger {

    /** Propriété système pour changer le fichier de log (utilisée par les tests). */
    public static final String LOG_FILE_PROPERTY = "skycourier.log";
    /** Emplacement par défaut du fichier de log, relatif au dossier de lancement. */
    public static final String DEFAULT_LOG_FILE = "logs/game.log";

    private final Logger logger = Logger.getLogger("tn.enicar.skycourier");
    private final Path logFile;

    private GameLogger() {
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.ALL);
        LineFormatter formatter = new LineFormatter();
        logger.addHandler(new ConsoleHandler(formatter));
        this.logFile = openLogFile(formatter);
    }

    /** Porte-instance chargé à la demande : garantit une instance unique sans synchronisation. */
    private static final class Holder {
        private static final GameLogger INSTANCE = new GameLogger();
    }

    /** @return l'unique instance du journal de jeu. */
    public static GameLogger getInstance() {
        return Holder.INSTANCE;
    }

    /** @return le fichier de log effectivement utilisé, ou {@code null} si seule la console est active. */
    public Path getLogFile() {
        return logFile;
    }

    public void info(String message) {
        logger.log(Level.INFO, message);
    }

    /** Trace une transition d'état : {@code subject: FROM -> TO}. */
    public void state(String subject, String from, String to) {
        logger.log(LogCategory.STATE, subject + ": " + from + " -> " + to);
    }

    public void decorator(String message) {
        logger.log(LogCategory.DECORATOR, message);
    }

    public void entity(String message) {
        logger.log(LogCategory.ENTITY, message);
    }

    public void collision(String message) {
        logger.log(LogCategory.COLLISION, message);
    }

    public void level(String message) {
        logger.log(LogCategory.LEVEL, message);
    }

    public void ai(String message) {
        logger.log(LogCategory.AI, message);
    }

    public void error(String message, Throwable cause) {
        logger.log(LogCategory.ERROR, message, cause);
    }

    private Path openLogFile(Formatter formatter) {
        Path file = Path.of(System.getProperty(LOG_FILE_PROPERTY, DEFAULT_LOG_FILE)).toAbsolutePath();
        try {
            Files.createDirectories(file.getParent());
            FileHandler handler = new FileHandler(file.toString(), true);
            handler.setEncoding("UTF-8");
            handler.setFormatter(formatter);
            logger.addHandler(handler);
            return file;
        } catch (IOException | SecurityException e) {
            // Le jeu reste jouable sans fichier : on prévient et on garde la console.
            System.err.println("[GameLogger] Impossible d'ouvrir " + file + " (" + e.getMessage()
                    + ") : traces affichées sur la console uniquement.");
            return null;
        }
    }

    /** Formate une trace sur une ligne : {@code [yyyy-MM-dd HH:mm:ss] [CATEGORIE] message}. */
    static final class LineFormatter extends Formatter {
        private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        @Override
        public String format(LogRecord record) {
            LocalDateTime time = LocalDateTime.ofInstant(record.getInstant(), ZoneId.systemDefault());
            StringBuilder line = new StringBuilder()
                    .append('[').append(TIMESTAMP.format(time)).append("] [")
                    .append(record.getLevel().getName()).append("] ")
                    .append(formatMessage(record)).append(System.lineSeparator());
            if (record.getThrown() != null) {
                StringWriter trace = new StringWriter();
                record.getThrown().printStackTrace(new PrintWriter(trace));
                line.append(trace);
            }
            return line.toString();
        }
    }

    /** Recopie sur la sortie standard, vidée à chaque trace pour suivre le jeu en direct. */
    private static final class ConsoleHandler extends StreamHandler {
        ConsoleHandler(Formatter formatter) {
            super(System.out, formatter);
            setLevel(Level.ALL);
        }

        @Override
        public synchronized void publish(LogRecord record) {
            super.publish(record);
            flush();
        }

        @Override
        public synchronized void close() {
            flush(); // ne jamais fermer System.out
        }
    }
}
