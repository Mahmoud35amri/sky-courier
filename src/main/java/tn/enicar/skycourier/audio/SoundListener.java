package tn.enicar.skycourier.audio;

import java.util.EnumMap;
import java.util.Map;
import tn.enicar.skycourier.event.GameEvent;
import tn.enicar.skycourier.event.GameEventListener;

/**
 * Observateur : joue l'effet sonore associé à chaque événement de jeu.
 */
public final class SoundListener implements GameEventListener {

    private static final Map<GameEvent.Type, Sound> SOUNDS = new EnumMap<>(GameEvent.Type.class);

    static {
        SOUNDS.put(GameEvent.Type.PLAYER_JUMPED, Sound.JUMP);
        SOUNDS.put(GameEvent.Type.SHOT_FIRED, Sound.SHOOT);
        SOUNDS.put(GameEvent.Type.SHIELD_ABSORBED, Sound.SHIELD_HIT);
        SOUNDS.put(GameEvent.Type.PLAYER_DIED, Sound.DEATH);
        SOUNDS.put(GameEvent.Type.CHIP_COLLECTED, Sound.CHIP);
        SOUNDS.put(GameEvent.Type.POWER_UP_TAKEN, Sound.POWER_UP);
        SOUNDS.put(GameEvent.Type.ENEMY_STOMPED, Sound.STOMP);
        SOUNDS.put(GameEvent.Type.ENEMY_SHOT, Sound.STOMP);
        SOUNDS.put(GameEvent.Type.CHECKPOINT_REACHED, Sound.CHECKPOINT);
        SOUNDS.put(GameEvent.Type.LEVEL_COMPLETED, Sound.LEVEL_UP);
        SOUNDS.put(GameEvent.Type.BOSS_SLAM, Sound.SLAM);
        SOUNDS.put(GameEvent.Type.BOSS_HIT, Sound.BOSS_HIT);
        SOUNDS.put(GameEvent.Type.BOSS_DEFEATED, Sound.EXPLOSION);
        SOUNDS.put(GameEvent.Type.EXIT_OPENED, Sound.CHECKPOINT);
    }

    @Override
    public void onEvent(GameEvent event) {
        Sound sound = SOUNDS.get(event.type());
        if (sound != null) {
            sound.play();
        }
    }
}
