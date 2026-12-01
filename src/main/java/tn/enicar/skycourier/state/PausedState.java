package tn.enicar.skycourier.state;

import java.awt.Color;
import java.util.List;
import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Game;

/**
 * Pause : le temps de jeu (et donc la durée des power-ups) est figé.
 */
public final class PausedState implements GameState {

    private static final Color ACCENT = new Color(255, 209, 102);

    @Override
    public String name() {
        return "PAUSED";
    }

    @Override
    public void update(Game game, double dt) {
        if (game.getInput().wasPressed(Action.PAUSE)) {
            game.setState(new PlayingState());
        } else if (game.getInput().wasPressed(Action.MENU)) {
            game.endRun("ABANDONED");
            game.setState(new MenuState());
        }
    }

    @Override
    public void render(Screen screen, Game game) {
        screen.drawWorld(game);
        screen.drawHud(game);
        screen.drawOverlay("PAUSE", ACCENT, List.of("Échap / P : reprendre", "M : abandonner et revenir au menu"));
    }
}
