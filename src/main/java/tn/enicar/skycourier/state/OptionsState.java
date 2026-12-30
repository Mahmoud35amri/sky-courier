package tn.enicar.skycourier.state;

import java.util.List;
import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.core.Input;
import tn.enicar.skycourier.core.Settings;

/**
 * Écran Options : difficulté (nombre de vies), son, volume, plein écran, limite d'images/s et GPU.
 * Haut/bas : choisir une ligne ; gauche/droite : changer la valeur ; Entrée/Échap : menu.
 */
public final class OptionsState implements GameState {

    private static final int DIFFICULTY = 0;
    private static final int SOUND = 1;
    private static final int VOLUME = 2;
    private static final int FULLSCREEN = 3;
    private static final int FPS = 4;
    private static final int ROWS = 6;

    private int selected;

    @Override
    public String name() {
        return "OPTIONS";
    }

    @Override
    public void update(Game game, double dt) {
        Input input = game.getInput();
        if (input.wasPressed(Action.UP)) {
            selected = (selected + ROWS - 1) % ROWS;
        } else if (input.wasPressed(Action.DOWN)) {
            selected = (selected + 1) % ROWS;
        } else if (input.wasPressed(Action.LEFT)) {
            change(game, -1);
        } else if (input.wasPressed(Action.RIGHT)) {
            change(game, 1);
        } else if (input.wasPressed(Action.CONFIRM) || input.wasPressed(Action.PAUSE)) {
            game.setState(new MenuState());
        }
    }

    private void change(Game game, int step) {
        Settings settings = game.getSettings();
        switch (selected) {
            case DIFFICULTY -> game.setDifficulty(step > 0 ? game.getDifficulty().next() : game.getDifficulty().previous());
            case SOUND -> game.updateSettings(settings.withSound(!settings.sound()));
            case VOLUME -> game.updateSettings(settings.withVolume(settings.volume() + step * Settings.VOLUME_STEP));
            case FULLSCREEN -> game.updateSettings(settings.withFullscreen(!settings.fullscreen()));
            case FPS -> game.updateSettings(settings.stepFpsLimit(step));
            default -> game.updateSettings(settings.withGpu(!settings.gpu()));
        }
    }

    @Override
    public void render(Screen screen, Game game) {
        screen.drawOptions(rows(game), selected);
    }

    static List<String> rows(Game game) {
        Settings settings = game.getSettings();
        return List.of(
                "Difficulté :  ‹ " + game.getDifficulty().getLabel() + " ›   (" + game.getDifficulty().getLives() + " vies)",
                "Son :  ‹ " + (settings.sound() ? "Activé" : "Coupé") + " ›",
                "Volume :  ‹ " + settings.volume() + " % ›",
                "Plein écran :  ‹ " + (settings.fullscreen() ? "Oui" : "Non") + " ›",
                "Images/s max :  ‹ " + (settings.fpsLimit() == Settings.UNLIMITED ? "Illimité" : settings.fpsLimit()) + " ›",
                "Accélération GPU :  ‹ " + (settings.gpu() ? "Oui" : "Non") + " ›");
    }
}
