package tn.enicar.skycourier.state;

import tn.enicar.skycourier.core.Game;

/**
 * État du patron <b>State</b> appliqué au jeu ({@link Game} est le contexte).
 * <pre>
 *            ┌────────► OPTIONS ─┐
 *  MENU ◄────┴───────────────────┘
 *   │ Démarrer
 *   ▼
 * PLAYING ⇄ PAUSED ──(M)──► MENU
 *   │ plus de vies      │ dernier niveau terminé
 *   ▼                   ▼
 * GAME_OVER ──► MENU   VICTORY ──► MENU
 * </pre>
 * Chaque état gère ses touches, sa logique et ce qu'il affiche ; les transitions passent par
 * {@link Game#setState(GameState)} qui les trace dans le log.
 */
public interface GameState {

    /** Nom affiché dans les traces (MENU, PLAYING...). */
    String name();

    /** Appelé à l'entrée dans l'état. */
    default void enter(Game game) {
    }

    void update(Game game, double dt);

    void render(Screen screen, Game game);
}
