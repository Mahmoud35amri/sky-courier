package tn.enicar.skycourier.boss;

import tn.enicar.skycourier.world.World;

/**
 * État du patron <b>State</b> appliqué au boss ({@link Warden} est le contexte).
 * <pre>
 * AIMING ──(fin de visée)──▶ SLAM ──(touche le sol)──▶ STUNNED ──(délai)──▶ AIMING
 *    ▲                                                   │
 *    └──────────────(coup reçu, s'il reste des PV)───────┘
 * </pre>
 * Chaque phase choisit aussi la stratégie de déplacement du boss (patron Strategy).
 */
interface WardenPhase {

    /** Nom affiché dans les traces : {@code Warden#9: AIMING -> SLAM}. */
    String name();

    /** Appelé à l'entrée dans la phase. */
    void enter(Warden warden);

    void update(Warden warden, World world, double dt);

    /** Le boss peut-il être touché (écrasé, abattu) ? */
    default boolean vulnerable() {
        return false;
    }

    /** Le contact blesse-t-il le coursier ? */
    default boolean harmful() {
        return true;
    }

    /** Afficher le faisceau d'alerte (le boss va plonger) ? */
    default boolean warning() {
        return false;
    }
}
