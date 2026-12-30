package tn.enicar.skycourier.state;

import java.awt.Color;
import java.util.List;
import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Game;

/**
 * Victoire : le dernier niveau est terminé.
 */
public final class VictoryState implements GameState {

    private static final Color ACCENT = new Color(6, 214, 160);

    @Override
    public String name() {
        return "VICTORY";
    }

    @Override
    public void enter(Game game) {
        game.endRun(name());
    }

    @Override
    public void update(Game game, double dt) {
        if (game.getInput().wasPressed(Action.CONFIRM)) {
            game.setState(new MenuState());
        }
    }

    @Override
    public void render(Screen screen, Game game) {
        screen.drawWorld(game);
        screen.drawHud(game);
        screen.drawOverlay("VICTOIRE !", ACCENT, List.of(
                "Toutes les livraisons sont faites.",
                "Score final : " + game.getScore() + "   -   Temps : " + Game.formatClock(game.getPlayTime()),
                recordLine(game),
                "Entrée : menu principal"));
    }

    /** Ligne « record » commune aux écrans de fin de partie. */
    static String recordLine(Game game) {
        return game.isNewRecord() ? "Nouveau record !" : "Meilleur score : " + game.getBestScore();
    }
}
