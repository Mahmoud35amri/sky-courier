package tn.enicar.skycourier.state;

import java.util.List;
import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.core.Input;

/**
 * Menu principal : Démarrer, Options, Quitter.
 */
public final class MenuState implements GameState {

    static final List<String> ITEMS = List.of("Démarrer", "Options", "Quitter");
    private static final int START = 0;
    private static final int OPTIONS = 1;

    private int selected;

    @Override
    public String name() {
        return "MENU";
    }

    @Override
    public void update(Game game, double dt) {
        Input input = game.getInput();
        if (input.wasPressed(Action.UP)) {
            selected = (selected + ITEMS.size() - 1) % ITEMS.size();
        } else if (input.wasPressed(Action.DOWN)) {
            selected = (selected + 1) % ITEMS.size();
        } else if (input.wasPressed(Action.CONFIRM)) {
            if (selected == START) {
                game.startNewRun();
                game.setState(new PlayingState());
            } else if (selected == OPTIONS) {
                game.setState(new OptionsState());
            } else {
                game.requestExit();
            }
        }
    }

    @Override
    public void render(Screen screen, Game game) {
        screen.drawMenu(ITEMS, selected, game.getBestScore());
    }
}
