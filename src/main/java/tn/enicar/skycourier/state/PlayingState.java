package tn.enicar.skycourier.state;

import tn.enicar.skycourier.core.Action;
import tn.enicar.skycourier.core.Game;
import tn.enicar.skycourier.player.Player;
import tn.enicar.skycourier.world.Level;

/**
 * Partie en cours : une image de jeu = joueur, arbre du niveau, collisions, nettoyage,
 * expiration des power-ups, mort/réapparition, sortie du niveau.
 */
public final class PlayingState implements GameState {

    /** Distance sous le bas de l'écran à partir de laquelle une chute est mortelle. */
    private static final double FALL_MARGIN = 64;

    @Override
    public String name() {
        return "PLAYING";
    }

    @Override
    public void update(Game game, double dt) {
        if (game.getInput().wasPressed(Action.PAUSE)) {
            game.setState(new PausedState());
            return;
        }
        game.advanceClock(dt);
        Player player = game.getPlayer();
        Level level = game.getLevel();

        player.update(dt, game.getInput());
        level.update(dt);
        game.getCollisions().resolve(game);
        level.prune();
        player.expirePowerUps(game.getPlayTime());

        if (!player.isDead() && player.getY() > level.getHeightPx() + FALL_MARGIN) {
            game.killPlayer("fell into the void");
        }
        if (player.isRespawnReady()) {
            if (game.getLives() > 0) {
                game.respawnPlayer();
            } else {
                game.setState(new GameOverState());
            }
            return;
        }
        if (!player.isDead() && level.isExitReachedBy(player.getBounds())) {
            game.completeLevel();
        }
    }

    @Override
    public void render(Screen screen, Game game) {
        screen.drawWorld(game);
        screen.drawHud(game);
    }
}
