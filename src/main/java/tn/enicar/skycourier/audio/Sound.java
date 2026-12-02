package tn.enicar.skycourier.audio;

import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import tn.enicar.skycourier.logging.GameLogger;

/**
 * Effets sonores rétro, synthétisés au démarrage (ondes carrées) : aucun fichier audio.
 * <p>
 * Muets tant que {@link #enable()} n'a pas été appelé : les tests et les machines sans
 * carte son jouent sans bruit et sans erreur.
 */
public enum Sound {

    // Chaque note : fréquence de départ (Hz), fréquence d'arrivée (Hz), durée (s).
    JUMP(300, 620, 0.10),
    SHOOT(1400, 350, 0.09),
    CHIP(1047, 1047, 0.05, 1568, 1568, 0.09),
    POWER_UP(523, 523, 0.05, 659, 659, 0.05, 784, 784, 0.05, 1047, 1047, 0.10),
    STOMP(420, 140, 0.10),
    SHIELD_HIT(700, 350, 0.15),
    DEATH(520, 70, 0.45),
    CHECKPOINT(659, 659, 0.07, 988, 988, 0.12),
    LEVEL_UP(523, 523, 0.08, 659, 659, 0.08, 784, 784, 0.08, 1047, 1047, 0.20),
    SLAM(140, 40, 0.35),
    BOSS_HIT(330, 160, 0.18, 240, 120, 0.12),
    EXPLOSION(400, 30, 0.9);

    static final float SAMPLE_RATE = 22_050f;
    private static final double VOLUME = 0.18;
    /** Montée/descente du volume en début et fin de note, contre les « clics ». */
    private static final double RAMP = 0.004;
    private static final Map<Sound, Clip> CLIPS = new EnumMap<>(Sound.class);
    private static volatile boolean muted;
    /** Volume entre 0 et 1, appliqué au gain de chaque clip. */
    private static volatile double volume = 0.8;

    private final byte[] pcm;

    Sound(double... notes) {
        this.pcm = synthesize(notes);
    }

    /** Joue l'effet (le relance s'il était déjà en cours). Sans effet si le son est désactivé. */
    public void play() {
        Clip clip = CLIPS.get(this);
        if (clip == null || muted || volume <= 0) {
            return;
        }
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    /** Ouvre la sortie audio. À appeler une fois par l'application ; sans carte son, le jeu reste muet. */
    public static void enable() {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
        try {
            for (Sound sound : values()) {
                Clip clip = AudioSystem.getClip();
                clip.open(format, sound.pcm, 0, sound.pcm.length);
                applyVolume(clip);
                CLIPS.put(sound, clip);
            }
            GameLogger.getInstance().info("Sound enabled (" + CLIPS.size() + " effects)");
        } catch (LineUnavailableException | RuntimeException e) {
            CLIPS.values().forEach(Clip::close);
            CLIPS.clear();
            GameLogger.getInstance().info("Sound disabled: " + e.getMessage());
        }
    }

    /** Réglages de l'écran Options : son coupé ou non, volume en %. */
    public static void configure(boolean soundOn, int volumePercent) {
        muted = !soundOn;
        volume = Math.max(0, Math.min(100, volumePercent)) / 100.0;
        CLIPS.values().forEach(Sound::applyVolume);
    }

    /** Volume linéaire converti en gain (dB), borné par ce que la carte son accepte. */
    private static void applyVolume(Clip clip) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        double db = volume <= 0 ? gain.getMinimum() : 20 * Math.log10(volume);
        gain.setValue((float) Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
    }

    int sampleCount() {
        return pcm.length;
    }

    byte sample(int index) {
        return pcm[index];
    }

    /** Ondes carrées à fréquence glissante, une note après l'autre (PCM 8 bits signé, mono). */
    private static byte[] synthesize(double[] notes) {
        if (notes.length == 0 || notes.length % 3 != 0) {
            throw new IllegalArgumentException("notes : triplets (départ Hz, arrivée Hz, durée s) attendus");
        }
        int total = 0;
        for (int i = 2; i < notes.length; i += 3) {
            total += (int) (notes[i] * SAMPLE_RATE);
        }
        byte[] out = new byte[total];
        int pos = 0;
        double phase = 0;
        for (int i = 0; i < notes.length; i += 3) {
            int length = (int) (notes[i + 2] * SAMPLE_RATE);
            for (int n = 0; n < length; n++) {
                double progress = (double) n / length;
                phase += (notes[i] + (notes[i + 1] - notes[i]) * progress) / SAMPLE_RATE;
                double wave = (phase % 1.0) < 0.5 ? 1 : -1;
                double t = n / SAMPLE_RATE;
                double ramp = Math.min(1, Math.min(t, notes[i + 2] - t) / RAMP);
                double decay = 1 - 0.6 * progress;
                out[pos++] = (byte) Math.round(wave * VOLUME * ramp * decay * 127);
            }
        }
        return out;
    }
}
