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
    /** Vitesse de chute (px/s) à partir de laquelle l'atterrissage soulève de la poussière. */
    private static final double LANDING_DUST_SPEED = 400;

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

        boolean wasOnGround = player.isOnGround();
        double fallSpeed = player.getVelocityY();
        player.update(dt, game.getInput());
        kickUpDust(level, player, wasOnGround, fallSpeed);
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

    /** Poussière aux pieds au décollage, et à l'atterrissage après une vraie chute. */
    private static void kickUpDust(Level level, Player player, boolean wasOnGround, double fallSpeed) {
        if (!wasOnGround && player.isOnGround() && fallSpeed > LANDING_DUST_SPEED) {
            level.getEffects().dust(player.getCenterX(), player.getBottom(), 8);
        } else if (wasOnGround && player.getVelocityY() < 0) {
            level.getEffects().dust(player.getCenterX(), player.getBottom(), 4);
        }
    }

    @Override
    public void render(Screen screen, Game game) {
        screen.drawWorld(game);
        screen.drawHud(game);
    }
}
