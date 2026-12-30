package tn.enicar.skycourier.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import tn.enicar.skycourier.core.Difficulty;
import tn.enicar.skycourier.core.Game;

/**
 * Tests de jouabilité de bout en bout : un joueur automatique (touches uniquement) termine
 * chaque niveau, puis la partie complète jusqu'à l'écran de victoire.
 */
class PlaythroughTest {

    private static final double DT = 1 / 60.0;
    /** Temps de jeu maximal accordé par niveau, en secondes. */
    private static final double LEVEL_TIME_LIMIT = 120;

    private static Game newRunOnLevel(int index) {
        Game game = new Game();
        game.setDifficulty(Difficulty.NORMAL);
        game.startNewRun();
        game.setState(new PlayingState());
        for (int i = 0; i < index; i++) {
            game.completeLevel(); // saute directement au niveau testé
        }
        return game;
    }

    /** Joue jusqu'à la fin du niveau courant (ou de la partie, ou du temps imparti). */
    private static void playCurrentLevel(Game game, AutoPilot pilot) {
        int level = game.getLevel().getNumber();
        double start = game.getPlayTime();
        while (game.getState() instanceof PlayingState
                && game.getLevel().getNumber() == level
                && game.getPlayTime() - start < LEVEL_TIME_LIMIT) {
            pilot.step();
            game.update(DT);
        }
    }

    @ParameterizedTest(name = "le niveau {0} (indice) est terminable")
    @ValueSource(ints = {0, 1, 2, 3})
    void everyLevelCanBeFinished(int index) {
        Game game = newRunOnLevel(index);
        playCurrentLevel(game, new AutoPilot(game));

        assertTrue(game.getLevel().getNumber() > index + 1 || "VICTORY".equals(game.getState().name()),
                "niveau " + (index + 1) + " non terminé : état " + game.getState().name()
                        + ", vies " + game.getLives() + ", x=" + Math.round(game.getPlayer().getX()));
    }

    @Test
    void aFullRunReachesVictoryWithNormalDifficulty() {
        Game game = newRunOnLevel(0);
        AutoPilot pilot = new AutoPilot(game);
        for (int i = 0; i < game.getLevelCount() && game.getState() instanceof PlayingState; i++) {
            playCurrentLevel(game, pilot);
        }
        assertEquals("VICTORY", game.getState().name(), "vies restantes : " + game.getLives());
        assertTrue(game.getScore() > 3 * Game.LEVEL_BONUS);
    }
}
