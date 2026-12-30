package tn.enicar.skycourier.state;

import java.awt.Color;
import java.util.List;
import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Game;

/**
 * Fin de partie : plus aucune vie.
 */
public final class GameOverState implements GameState {

    private static final Color ACCENT = new Color(239, 71, 111);

    @Override
    public String name() {
        return "GAME_OVER";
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
        screen.drawOverlay("GAME OVER", ACCENT, List.of(
                "Livraison échouée au niveau " + game.getLevel().getNumber(),
                "Score final : " + game.getScore(),
                VictoryState.recordLine(game),
                "Entrée : menu principal"));
    }
}
