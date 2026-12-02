package tn.enicar.skycourier.audio;

import java.util.EnumMap;
import java.util.Map;
import tn.enicar.skycourier.event.GameEvent;
import tn.enicar.skycourier.event.GameEventListener;

/**
 * Observateur : joue l'effet sonore associé à chaque événement de jeu.
 */
public final class SoundListener implements GameEventListener {

    private static final Map<GameEvent.Type, Sound> SOUNDS = new EnumMap<>(Map.of(
            GameEvent.Type.PLAYER_JUMPED, Sound.JUMP,
            GameEvent.Type.SHOT_FIRED, Sound.SHOOT,
            GameEvent.Type.SHIELD_ABSORBED, Sound.SHIELD_HIT,
            GameEvent.Type.PLAYER_DIED, Sound.DEATH,
            GameEvent.Type.CHIP_COLLECTED, Sound.CHIP,
            GameEvent.Type.POWER_UP_TAKEN, Sound.POWER_UP,
            GameEvent.Type.ENEMY_STOMPED, Sound.STOMP,
            GameEvent.Type.ENEMY_SHOT, Sound.STOMP,
            GameEvent.Type.CHECKPOINT_REACHED, Sound.CHECKPOINT,
            GameEvent.Type.LEVEL_COMPLETED, Sound.LEVEL_UP));

    @Override
    public void onEvent(GameEvent event) {
        Sound sound = SOUNDS.get(event.type());
        if (sound != null) {
            sound.play();
        }
    }
}
