package tn.enicar.skycourier.state;

import java.awt.Color;
import java.util.List;
import tn.enicar.skycourier.core.Game;

/**
 * Ce qu'un état de jeu peut demander à l'affichage. Les états décident <i>quoi</i> montrer,
 * l'implémentation Swing ({@code ui.Renderer}) décide <i>comment</i> le dessiner : la logique
 * des états ne dépend pas de l'interface graphique (et se teste sans écran).
 */
public interface Screen {

    /** Fond, niveau (arbre Composite) et coursier, vus par la caméra. */
    void drawWorld(Game game);

    /** Score, vies, temps, niveau, power-ups actifs, état du joueur. */
    void drawHud(Game game);

    /** Menu principal ; {@code bestScore} vaut 0 tant qu'aucun record n'existe. */
    void drawMenu(List<String> items, int selected, int bestScore);

    /** Écran Options : une ligne par réglage, {@code selected} est la ligne active. */
    void drawOptions(List<String> rows, int selected);

    /** Écran de transition (Pause, Game Over, Victoire) affiché par-dessus le jeu. */
    void drawOverlay(String title, Color accent, List<String> lines);
}
