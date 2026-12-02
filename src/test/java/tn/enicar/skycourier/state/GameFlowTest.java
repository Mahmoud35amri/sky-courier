package tn.enicar.skycourier.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.event.KeyEvent;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.enicar.skycourier.core.Difficulty;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.core.Settings;
import tn.enicar.skycourier.core.SettingsStore;
import tn.enicar.skycourier.event.GameEvent;
import tn.enicar.skycourier.logging.GameLogger;
import tn.enicar.skycourier.player.DeadState;
import tn.enicar.skycourier.world.Checkpoint;

class GameFlowTest {

    private static final double DT = 1 / 60.0;

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game();
    }

    private void press(int keyCode) {
        game.getInput().keyDown(keyCode);
        game.update(DT);
        game.getInput().keyUp(keyCode);
    }

    private void frames(int count) {
        for (int i = 0; i < count; i++) {
            game.update(DT);
        }
    }

    private String state() {
        return game.getState().name();
    }

    @Test
    void startPauseResume() {
        assertEquals("MENU", state());

        press(KeyEvent.VK_ENTER);
        assertEquals("PLAYING", state());
        assertEquals(1, game.getLevel().getNumber());
        assertEquals(Difficulty.NORMAL.getLives(), game.getLives());

        frames(30);
        press(KeyEvent.VK_ESCAPE);
        assertEquals("PAUSED", state());
        double frozen = game.getPlayTime();
        frames(30);
        assertEquals(frozen, game.getPlayTime(), "le temps est figé en pause");

        press(KeyEvent.VK_ESCAPE);
        assertEquals("PLAYING", state());
    }

    @Test
    void losingAllLivesLeadsToGameOverThenMenu() {
        press(KeyEvent.VK_ENTER);
        int lives = game.getLives();
        for (int i = 0; i < lives; i++) {
            game.killPlayer("test");
            frames((int) (DeadState.DURATION / DT) + 5);
        }
        assertEquals("GAME_OVER", state());
        assertEquals(0, game.getLives());

        press(KeyEvent.VK_ENTER);
        assertEquals("MENU", state());
    }

    @Test
    void completingEveryLevelLeadsToVictory() {
        press(KeyEvent.VK_ENTER);
        for (int i = 1; i < game.getLevelCount(); i++) {
            game.completeLevel();
            assertEquals(i + 1, game.getLevel().getNumber());
            assertEquals("PLAYING", state());
        }
        game.completeLevel();
        assertEquals("VICTORY", state());
        assertEquals(Game.LEVEL_BONUS * game.getLevelCount(), game.getScore());
    }

    @Test
    void afterTouchingACheckpointThePlayerRespawnsThere() {
        press(KeyEvent.VK_ENTER);
        Checkpoint flag = game.getLevel().getCheckpoints().entitiesOf(Checkpoint.class).findFirst().orElseThrow();

        game.reachCheckpoint(flag);
        assertTrue(flag.isActive());
        game.killPlayer("test");
        frames((int) (DeadState.DURATION / DT) + 5);

        assertEquals("IDLE", game.getPlayer().getState().name(), "réapparu");
        assertEquals(flag.getFootX(), game.getPlayer().getCenterX(), 1e-9);
        assertEquals(flag.getFootY(), game.getPlayer().getBottom(), 1.0);
    }

    @Test
    void gameplayIsPublishedToObservers() {
        List<GameEvent.Type> heard = new ArrayList<>();
        game.getEvents().subscribe(e -> heard.add(e.type()));
        press(KeyEvent.VK_ENTER);

        press(KeyEvent.VK_SPACE);
        game.reachCheckpoint(game.getLevel().getCheckpoints().entitiesOf(Checkpoint.class).findFirst().orElseThrow());
        game.killPlayer("test");

        assertEquals(List.of(GameEvent.Type.PLAYER_JUMPED, GameEvent.Type.CHECKPOINT_REACHED, GameEvent.Type.PLAYER_DIED),
                heard);
    }

    @Test
    void optionsChangeTheNumberOfLives() {
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);
        assertEquals("OPTIONS", state());

        press(KeyEvent.VK_RIGHT);
        assertEquals(Difficulty.HARD, game.getDifficulty());
        press(KeyEvent.VK_ESCAPE);
        assertEquals("MENU", state());

        press(KeyEvent.VK_ENTER); // nouveau menu : « Démarrer » est sélectionné
        assertEquals(1, game.getLives());
    }

    @Test
    void optionsToggleSoundVolumeAndFullscreen() {
        Settings before = game.getSettings();
        press(KeyEvent.VK_DOWN);
        press(KeyEvent.VK_ENTER);

        press(KeyEvent.VK_DOWN); // Son
        press(KeyEvent.VK_RIGHT);
        press(KeyEvent.VK_DOWN); // Volume
        press(KeyEvent.VK_RIGHT);
        press(KeyEvent.VK_DOWN); // Plein écran
        press(KeyEvent.VK_RIGHT);

        Settings after = game.getSettings();
        try {
            assertEquals(!before.sound(), after.sound());
            assertEquals(Math.min(100, before.volume() + Settings.VOLUME_STEP), after.volume());
            assertEquals(!before.fullscreen(), after.fullscreen());
            assertEquals(after, SettingsStore.fromSystemProperties().load(), "enregistré");
        } finally {
            game.updateSettings(before);
        }
    }

    @Test
    void quitFromTheMenuRequestsExit() {
        press(KeyEvent.VK_UP); // de « Démarrer » à « Quitter » (menu circulaire)
        press(KeyEvent.VK_ENTER);
        assertTrue(game.isExitRequested());
    }

    @Test
    void sessionIsTracedInTheLogFile() throws Exception {
        press(KeyEvent.VK_ENTER);
        press(KeyEvent.VK_ESCAPE);
        press(KeyEvent.VK_M);

        String log = Files.readString(GameLogger.getInstance().getLogFile(), StandardCharsets.UTF_8);
        assertTrue(log.contains("[STATE] Game: MENU -> PLAYING"));
        assertTrue(log.contains("[STATE] Game: PLAYING -> PAUSED"));
        assertTrue(log.contains("[STATE] Game: PAUSED -> MENU"));
        assertTrue(log.contains("[INFO] Game started"));
        assertTrue(log.contains("[INFO] Final score:"));
        assertTrue(log.contains("[LEVEL] Level 1 \"Rooftop Run\" built"));
        assertTrue(log.contains("[ENTITY] Created Crawler#"));
    }
}
