package tn.enicar.skycourier.audio;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SoundTest {

    @Test
    void everyEffectIsSynthesizedAndAudible() {
        for (Sound sound : Sound.values()) {
            assertTrue(sound.sampleCount() > Sound.SAMPLE_RATE * 0.05, sound + " trop court");
            int peak = 0;
            for (int i = 0; i < sound.sampleCount(); i++) {
                peak = Math.max(peak, Math.abs(sound.sample(i)));
            }
            assertTrue(peak > 10, sound + " est silencieux");
        }
    }

    @Test
    void playingWithoutEnablingIsSilentAndSafe() {
        assertDoesNotThrow(() -> Sound.JUMP.play());
    }
}
