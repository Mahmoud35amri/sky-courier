package tn.enicar.skycourier.core;

import java.util.List;
import java.util.Locale;

/**
 * Réglages du joueur (écran Options), conservés entre les sessions par {@link SettingsStore}.
 * Immuable : chaque modification renvoie une nouvelle instance.
 *
 * @param volume   volume des effets en %, de 0 à 100 par pas de {@link #VOLUME_STEP}
 * @param fpsLimit images par seconde maximales, l'une des {@link #FPS_LIMITS} ({@link #UNLIMITED} = sans limite)
 * @param gpu      rendu accéléré par la carte graphique (OpenGL), appliqué au prochain lancement
 */
public record Settings(boolean sound, int volume, boolean fullscreen, int fpsLimit, boolean gpu) {

    public static final int VOLUME_STEP = 10;
    public static final int UNLIMITED = 0;
    /** Limites proposées, de la plus basse à « sans limite ». */
    public static final List<Integer> FPS_LIMITS = List.of(30, 60, 120, 144, 165, 240, UNLIMITED);
    private static final int DEFAULT_FPS = 60;
    public static final Settings DEFAULT = new Settings(true, 80, false, DEFAULT_FPS, true);

    public Settings {
        volume = normalizeVolume(volume);
        if (!FPS_LIMITS.contains(fpsLimit)) {
            fpsLimit = DEFAULT_FPS;
        }
    }

    public Settings withSound(boolean value) {
        return new Settings(value, volume, fullscreen, fpsLimit, gpu);
    }

    /** Volume borné à 0..100 et arrondi au pas le plus proche. */
    public Settings withVolume(int value) {
        return new Settings(sound, value, fullscreen, fpsLimit, gpu);
    }

    public Settings withFullscreen(boolean value) {
        return new Settings(sound, volume, value, fpsLimit, gpu);
    }

    /** Limite voisine dans {@link #FPS_LIMITS} ({@code step} = +1 ou -1), bornée aux extrémités. */
    public Settings stepFpsLimit(int step) {
        int index = Math.max(0, Math.min(FPS_LIMITS.size() - 1, FPS_LIMITS.indexOf(fpsLimit) + step));
        return new Settings(sound, volume, fullscreen, FPS_LIMITS.get(index), gpu);
    }

    public Settings withGpu(boolean value) {
        return new Settings(sound, volume, fullscreen, fpsLimit, value);
    }

    /** Résumé pour le log : {@code sound=on, volume=80%, fullscreen=off, fps=60, gpu=on}. */
    public String describe() {
        return String.format(Locale.ROOT, "sound=%s, volume=%d%%, fullscreen=%s, fps=%s, gpu=%s",
                sound ? "on" : "off", volume, fullscreen ? "on" : "off",
                fpsLimit == UNLIMITED ? "unlimited" : Integer.toString(fpsLimit), gpu ? "on" : "off");
    }

    private static int normalizeVolume(int value) {
        int bounded = Math.max(0, Math.min(100, value));
        return Math.round(bounded / (float) VOLUME_STEP) * VOLUME_STEP;
    }
}
