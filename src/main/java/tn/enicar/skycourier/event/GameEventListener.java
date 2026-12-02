package tn.enicar.skycourier.event;

/**
 * Observateur du patron <b>Observer</b> : réagit aux événements publiés par l'{@link EventBus}.
 * Exemples : {@code audio.SoundListener} (effets sonores), {@code world.EffectsListener} (particules).
 */
@FunctionalInterface
public interface GameEventListener {

    void onEvent(GameEvent event);
}
