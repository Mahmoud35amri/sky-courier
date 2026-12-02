package tn.enicar.skycourier.enemy;

import tn.enicar.skycourier.world.Mobile;
import tn.enicar.skycourier.world.World;

/**
 * Stratégie du patron <b>Strategy</b> : un algorithme de déplacement interchangeable.
 * <p>
 * Un {@link Enemy} (le contexte) délègue son déplacement à sa stratégie courante et peut en
 * changer pendant la partie (ex. un {@link Hunter} passe de {@link HoverStrategy} à
 * {@link ChaseStrategy} quand le joueur s'approche). Les stratégies ne voient qu'un {@link Mobile} :
 * les plates-formes mobiles ({@code platform.MovingPlatform}) réutilisent les mêmes algorithmes.
 */
public interface MovementStrategy {

    void move(Mobile body, World world, double dt);

    /** Nom affiché dans les traces. */
    default String name() {
        return getClass().getSimpleName();
    }
}
