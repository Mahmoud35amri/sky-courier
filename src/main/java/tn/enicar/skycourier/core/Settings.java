package tn.enicar.skycourier.core;

import java.util.Locale;

/**
 * Réglages du joueur (écran Options), conservés entre les sessions par {@link SettingsStore}.
 * Immuable : chaque modification renvoie une nouvelle instance.
 *
 * @param volume volume des effets en %, de 0 à 100 par pas de {@link #VOLUME_STEP}
 */
public record Settings(boolean sound, int volume, boolean fullscreen) {

    public static final int VOLUME_STEP = 10;
    public static final Settings DEFAULT = new Settings(true, 80, false);

    public Settings {
        volume = normalizeVolume(volume);
    }

    public Settings withSound(boolean value) {
        return new Settings(value, volume, fullscreen);
    }

    /** Volume borné à 0..100 et arrondi au pas le plus proche. */
    public Settings withVolume(int value) {
        return new Settings(sound, value, fullscreen);
    }

    public Settings withFullscreen(boolean value) {
        return new Settings(sound, volume, value);
    }

    /** Résumé pour le log : {@code sound=on, volume=80%, fullscreen=off}. */
    public String describe() {
        return String.format(Locale.ROOT, "sound=%s, volume=%d%%, fullscreen=%s",
                sound ? "on" : "off", volume, fullscreen ? "on" : "off");
    }

    private static int normalizeVolume(int value) {
        int bounded = Math.max(0, Math.min(100, value));
        return Math.round(bounded / (float) VOLUME_STEP) * VOLUME_STEP;
    }
}
