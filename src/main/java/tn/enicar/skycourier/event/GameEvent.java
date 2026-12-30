package tn.enicar.skycourier.event;

import java.awt.Color;
import java.util.Objects;

/**
 * Événement de jeu diffusé par le sujet ({@link EventBus}) aux observateurs : ce qui s'est passé,
 * où (coordonnées monde), et les détails utiles à l'affichage (points, texte, couleur).
 * Immuable : un même événement peut être lu par tous les observateurs sans risque.
 *
 * @param points points gagnés (0 si sans objet)
 * @param label  texte associé (nom du bonus...), ou {@code null}
 * @param tint   couleur associée (couleur du bonus...), ou {@code null}
 */
public record GameEvent(Type type, double x, double y, int points, String label, Color tint) {

    /** Les événements publiés par le jeu. */
    public enum Type {
        PLAYER_JUMPED,
        PLAYER_LANDED,
        SHOT_FIRED,
        SHIELD_ABSORBED,
        PLAYER_DIED,
        CHIP_COLLECTED,
        POWER_UP_TAKEN,
        ENEMY_STOMPED,
        ENEMY_SHOT,
        CHECKPOINT_REACHED,
        LEVEL_COMPLETED,
        BOSS_SLAM,
        BOSS_HIT,
        BOSS_DEFEATED,
        EXIT_OPENED
    }

    public GameEvent {
        Objects.requireNonNull(type, "type");
    }

    /** Événement sans détail (saut, tir, mort...). */
    public static GameEvent at(Type type, double x, double y) {
        return new GameEvent(type, x, y, 0, null, null);
    }

    /** Événement qui rapporte des points (puce, ennemi). */
    public static GameEvent scored(Type type, double x, double y, int points) {
        return new GameEvent(type, x, y, points, null, null);
    }
}
