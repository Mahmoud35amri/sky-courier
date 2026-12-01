package tn.enicar.skycourier.state;

import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.core.Input;

/**
 * Écran Options : choix de la difficulté (nombre de vies) avec les flèches gauche/droite.
 */
public final class OptionsState implements GameState {

    @Override
    public String name() {
        return "OPTIONS";
    }

    @Override
    public void update(Game game, double dt) {
        Input input = game.getInput();
        if (input.wasPressed(Action.LEFT)) {
            game.setDifficulty(game.getDifficulty().previous());
        } else if (input.wasPressed(Action.RIGHT)) {
            game.setDifficulty(game.getDifficulty().next());
        } else if (input.wasPressed(Action.CONFIRM) || input.wasPressed(Action.PAUSE)) {
            game.setState(new MenuState());
        }
    }

    @Override
    public void render(Screen screen, Game game) {
        screen.drawOptions(game.getDifficulty());
    }
}
