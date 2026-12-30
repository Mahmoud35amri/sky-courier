package tn.enicar.skycourier.ui;

import java.awt.Color;

/**
 * Ambiance visuelle d'un niveau : ciel, lueur d'horizon, silhouettes de la ville et météo.
 */
record Theme(Color skyTop, Color skyBottom, Color horizonGlow, Color farCity, Color nearCity,
             Color cityWindow, boolean stars, boolean moon, Weather weather) {

    /** Effet d'ambiance propre au niveau. */
    enum Weather { CLEAR, SEARCHLIGHTS, STORM }

    /** Niveau 1 « Rooftop Run » : crépuscule et lune. */
    static final Theme DUSK = new Theme(new Color(18, 20, 56), new Color(118, 50, 96), new Color(255, 130, 90, 80),
            new Color(38, 32, 74), new Color(50, 42, 92), new Color(255, 209, 102, 90), true, true, Weather.CLEAR);
    /** Niveau 2 « Neon Docks » : nuit bleutée, projecteurs. */
    static final Theme DOCKS = new Theme(new Color(5, 10, 30), new Color(18, 56, 94), new Color(255, 79, 216, 60),
            new Color(16, 32, 62), new Color(24, 44, 84), new Color(120, 230, 255, 90), true, false, Weather.SEARCHLIGHTS);
    /** Niveau 3 « Storm Spire » : orage, pluie et éclairs. */
    static final Theme STORM = new Theme(new Color(8, 10, 20), new Color(40, 46, 66), new Color(150, 170, 220, 35),
            new Color(22, 26, 40), new Color(30, 34, 52), new Color(190, 205, 255, 55), false, false, Weather.STORM);

    /** Niveau 4 « Core Tower » : alerte rouge autour de la tour du boss. */
    static final Theme CORE = new Theme(new Color(22, 6, 20), new Color(92, 20, 42), new Color(255, 70, 60, 90),
            new Color(40, 14, 30), new Color(58, 20, 42), new Color(255, 120, 90, 80), true, false, Weather.CLEAR);

    private static final Theme[] BY_LEVEL = {DUSK, DOCKS, STORM, CORE};

    /** Ambiance du niveau {@code number} (1, 2, 3... ; au-delà, elles se répètent). */
    static Theme forLevel(int number) {
        return BY_LEVEL[Math.floorMod(number - 1, BY_LEVEL.length)];
    }
}
