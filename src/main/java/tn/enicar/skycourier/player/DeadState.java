package tn.enicar.skycourier.player;

import tn.enicar.skycourier.core.Input;

/**
 * Le coursier est hors service : petit saut, chute hors de l'écran, puis le jeu le fait
 * réapparaître (ou passe en GAME_OVER s'il n'a plus de vies).
 */
public final class DeadState implements PlayerState {

    /** Durée de l'animation de mort avant réapparition, en secondes. */
    public static final double DURATION = 1.4;

    private double elapsed;

    @Override
    public String name() {
        return "DEAD";
    }

    @Override
    public void enter(Player player) {
        player.startDeathHop();
    }

    @Override
    public void handleInput(Player player, Input input) {
        // aucune commande n'est prise en compte
    }

    @Override
    public void update(Player player, double dt) {
        player.applyGhostPhysics(dt);
        elapsed += dt;
        if (elapsed >= DURATION) {
            player.markRespawnReady();
        }
    }
}
