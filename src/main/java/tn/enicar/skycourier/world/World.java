package tn.enicar.skycourier.world;

import java.awt.geom.Rectangle2D;
import tn.enicar.skycourier.event.GameEvent;
import java.util.Optional;

/**
 * Vue du niveau offerte aux composants pendant leur mise à jour : décor solide, position du
 * joueur et apparition de projectiles. Implémentée par {@link Level}.
 */
public interface World {

    /** @return vrai si le rectangle chevauche une tuile solide (les bords gauche/droit sont des murs). */
    boolean overlapsSolid(double x, double y, double width, double height);

    /** @return la boîte du joueur s'il est vivant, sinon vide. */
    Optional<Rectangle2D> getPlayerBounds();

    /** Ajoute un projectile au niveau. */
    void spawn(Projectile projectile);

    /**
     * Plate-forme dynamique sur laquelle des pieds qui descendent de {@code previousBottom} à
     * {@code bottom} se posent (la plus haute), s'il y en a une.
     */
    default Optional<DynamicPlatform> landingPlatform(double x, double width, double previousBottom, double bottom) {
        return Optional.empty();
    }

    /** Publie un événement de jeu émis par un composant du niveau (ex. plongeon du boss). */
    default void publish(GameEvent event) {
    }
}
