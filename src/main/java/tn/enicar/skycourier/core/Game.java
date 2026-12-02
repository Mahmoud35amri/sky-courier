package tn.enicar.skycourier.core;

import java.util.Locale;
import java.util.Objects;
import tn.enicar.skycourier.audio.Sound;
import tn.enicar.skycourier.audio.SoundListener;
import tn.enicar.skycourier.event.EventBus;
import tn.enicar.skycourier.event.GameEvent;
import tn.enicar.skycourier.factory.LevelFactory;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.player.Player;
import tn.enicar.skycourier.state.GameState;
import tn.enicar.skycourier.state.MenuState;
import tn.enicar.skycourier.state.VictoryState;
import tn.enicar.skycourier.world.Checkpoint;
import tn.enicar.skycourier.world.EffectsListener;
import tn.enicar.skycourier.world.Level;

/**
 * Le jeu : contexte du patron <b>State</b> pour les écrans ({@link GameState}).
 * <p>
 * Il conserve les données d'une partie (joueur, niveau, score, vies, horloge) et offre aux
 * états les opérations de haut niveau (démarrer, terminer un niveau, perdre une vie...).
 * Il ne dépend d'aucune classe Swing : l'interface graphique appelle {@link #update(double)}
 * puis demande à l'état courant de se dessiner.
 */
public class Game {

    /** Bonus accordé à la fin de chaque niveau. */
    public static final int LEVEL_BONUS = 500;

    private final GameLogger log = GameLogger.getInstance();
    private final Input input = new Input();
    private final CollisionHandler collisions = new CollisionHandler();
    private final HighScore highScore = HighScore.fromSystemProperties();
    private final EventBus events = new EventBus();
    private final SettingsStore settingsStore = SettingsStore.fromSystemProperties();
    private Settings settings = settingsStore.load();
    private GameState state = new MenuState();
    private Difficulty difficulty = Difficulty.NORMAL;
    private Player player;
    private Level level;
    private int levelIndex;
    private int score;
    private int lives;
    private long chipsInLevel;
    private double playTime;
    private double levelStartTime;
    private double respawnX;
    private double respawnY;
    private boolean exitRequested;
    private boolean newRecord;

    /** Abonne les observateurs standard : effets sonores et particules du niveau courant. */
    public Game() {
        events.subscribe(new SoundListener());
        events.subscribe(new EffectsListener(() -> level == null ? null : level.getEffects()));
        Sound.configure(settings.sound(), settings.volume());
    }

    /** Fait avancer le jeu d'une image. */
    public void update(double dt) {
        state.update(this, dt);
        input.endFrame();
    }

    /** Change d'écran et trace la transition : {@code Game: MENU -> PLAYING}. */
    public void setState(GameState next) {
        log.state("Game", state.name(), next.name());
        state = Objects.requireNonNull(next, "next");
        next.enter(this);
    }

    // ---------------------------------------------------------------- cycle de vie d'une partie

    public void startNewRun() {
        score = 0;
        lives = difficulty.getLives();
        playTime = 0;
        levelIndex = 0;
        newRecord = false;
        player = new Player(events);
        log.info("Game started (difficulty: " + difficulty + ", lives: " + lives + ")");
        loadLevel();
    }

    private void loadLevel() {
        level = LevelFactory.create(levelIndex);
        level.trackPlayer(player::livingBounds);
        level.connectEvents(events);
        player.enterWorld(level, level.getSpawnX(), level.getSpawnY());
        chipsInLevel = level.getCollectibles().countAlive();
        levelStartTime = playTime;
        respawnX = level.getSpawnX();
        respawnY = level.getSpawnY();
        log.entity("Player placed at " + player.position() + " in " + level.getName() + " \"" + level.getTitle() + "\"");
    }

    /** Sortie atteinte : niveau suivant, ou victoire après le dernier. */
    public void completeLevel() {
        addScore(LEVEL_BONUS);
        events.publish(GameEvent.scored(GameEvent.Type.LEVEL_COMPLETED, player.getCenterX(), player.getY(), LEVEL_BONUS));
        log.level("Level " + level.getNumber() + " completed in " + formatClock(playTime - levelStartTime)
                + " (+" + LEVEL_BONUS + ")");
        if (levelIndex + 1 < LevelFactory.levelCount()) {
            levelIndex++;
            log.level("Level changed: " + level.getNumber() + " -> " + (levelIndex + 1));
            loadLevel();
        } else {
            setState(new VictoryState());
        }
    }

    /** Trace la fin d'une partie et le score final. */
    public void endRun(String outcome) {
        log.info("Game ended: " + outcome + " (level " + level.getNumber() + ", time " + formatClock(playTime) + ")");
        log.info("Final score: " + score);
        newRecord = highScore.submit(score);
        if (newRecord) {
            log.info("New high score: " + score);
        }
    }

    // ---------------------------------------------------------------- événements de jeu

    public void hurtPlayer(String source) {
        if (player.takeHit(source)) {
            loseLife();
        }
    }

    public void killPlayer(String cause) {
        if (player.kill(cause)) {
            loseLife();
        }
    }

    private void loseLife() {
        lives = Math.max(0, lives - 1);
        log.info("Player lost a life (" + lives + " left)");
    }

    public void respawnPlayer() {
        player.respawnAt(respawnX, respawnY);
    }

    /** Drapeau touché : il devient le point de réapparition (jamais en arrière). */
    public void reachCheckpoint(Checkpoint flag) {
        if (!flag.activate()) {
            return;
        }
        log.level("Checkpoint reached: " + flag.getName() + " at " + flag.position());
        events.publish(GameEvent.at(GameEvent.Type.CHECKPOINT_REACHED, flag.getCenterX(), flag.getY() + 8));
        if (flag.getFootX() > respawnX) {
            respawnX = flag.getFootX();
            respawnY = flag.getFootY();
        }
    }

    public void addScore(int points) {
        score += points;
    }

    public void advanceClock(double dt) {
        playTime += dt;
    }

    public void requestExit() {
        exitRequested = true;
    }

    /** Applique et enregistre de nouveaux réglages (son immédiat ; l'affichage suit à l'image suivante). */
    public void updateSettings(Settings next) {
        settings = Objects.requireNonNull(next, "settings");
        settingsStore.save(next);
        Sound.configure(next.sound(), next.volume());
        log.info("Settings changed: " + next.describe());
    }

    public Settings getSettings() {
        return settings;
    }

    public void setDifficulty(Difficulty value) {
        difficulty = Objects.requireNonNull(value, "difficulty");
        log.info("Difficulty set to " + difficulty + " (" + difficulty.getLives() + " lives)");
    }

    // ---------------------------------------------------------------- accesseurs

    public GameState getState() {
        return state;
    }

    public Input getInput() {
        return input;
    }

    /** Sujet du patron Observer : publier ici, ou s'abonner pour réagir aux événements. */
    public EventBus getEvents() {
        return events;
    }

    public CollisionHandler getCollisions() {
        return collisions;
    }

    public Player getPlayer() {
        return player;
    }

    public Level getLevel() {
        return level;
    }

    public int getScore() {
        return score;
    }

    public int getBestScore() {
        return highScore.best();
    }

    /** La partie qui vient de se terminer a-t-elle battu le record ? */
    public boolean isNewRecord() {
        return newRecord;
    }

    public int getLives() {
        return lives;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public double getPlayTime() {
        return playTime;
    }

    /** Secondes écoulées depuis le début du niveau courant (bandeau de titre). */
    public double getTimeInLevel() {
        return playTime - levelStartTime;
    }

    public long getChipsInLevel() {
        return chipsInLevel;
    }

    public long getChipsCollected() {
        return chipsInLevel - level.getCollectibles().countAlive();
    }

    public int getLevelCount() {
        return LevelFactory.levelCount();
    }

    public boolean isExitRequested() {
        return exitRequested;
    }

    /** Formate un temps en {@code mm:ss}. */
    public static String formatClock(double seconds) {
        long total = (long) seconds;
        return String.format(Locale.ROOT, "%02d:%02d", total / 60, total % 60);
    }
}
