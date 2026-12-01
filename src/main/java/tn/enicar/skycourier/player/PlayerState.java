package tn.enicar.skycourier.player;

import tn.enicar.skycourier.core.Input;

/**
 * État du patron <b>State</b> appliqué au coursier ({@link Player} est le contexte).
 * <p>
 * Chaque état décide comment réagir aux touches et quand passer à un autre état ;
 * le joueur ne contient aucun {@code if (state == ...)}.
 * <pre>
 * IDLE ⇄ RUNNING → JUMPING → IDLE/RUNNING
 *   ↘ ATTACKING ↙        (tout état) → DEAD → IDLE (réapparition)
 * </pre>
 */
public interface PlayerState {

    /** Nom affiché dans les traces et le HUD (IDLE, RUNNING...). */
    String name();

    /** Appelé à l'entrée dans l'état. */
    default void enter(Player player) {
    }

    void handleInput(Player player, Input input);

    void update(Player player, double dt);
}
