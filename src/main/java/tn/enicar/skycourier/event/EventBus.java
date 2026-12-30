package tn.enicar.skycourier.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Sujet du patron <b>Observer</b> : les émetteurs (joueur, collisions, jeu) publient des
 * {@link GameEvent} sans connaître ceux qui y réagissent (son, particules...).
 * Ajouter une réaction = abonner un nouvel observateur, sans toucher aux émetteurs.
 */
public final class EventBus {

    private final List<GameEventListener> listeners = new ArrayList<>();

    public void subscribe(GameEventListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void unsubscribe(GameEventListener listener) {
        listeners.remove(listener);
    }

    /**
     * Prévient chaque observateur, dans l'ordre d'abonnement. Un observateur en échec est tracé
     * mais n'empêche ni les autres ni la partie de continuer (ce ne sont que des réactions).
     */
    public void publish(GameEvent event) {
        Objects.requireNonNull(event, "event");
        for (GameEventListener listener : List.copyOf(listeners)) {
            try {
                listener.onEvent(event);
            } catch (RuntimeException e) {
                GameLogger.getInstance().error("Listener failed on " + event.type(), e);
            }
        }
    }

    public int listenerCount() {
        return listeners.size();
    }
}
