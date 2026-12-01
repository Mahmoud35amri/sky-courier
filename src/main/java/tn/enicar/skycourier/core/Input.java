package tn.enicar.skycourier.core;

import java.util.HashSet;
import java.util.Set;

/**
 * État du clavier pour une image : touches maintenues et touches appuyées pendant l'image.
 * Alimenté par l'interface Swing, lu par les états du jeu et du joueur.
 */
public final class Input {

    private final Set<Integer> held = new HashSet<>();
    private final Set<Integer> pressed = new HashSet<>();

    public void keyDown(int keyCode) {
        if (held.add(keyCode)) { // ignore la répétition automatique du clavier
            pressed.add(keyCode);
        }
    }

    public void keyUp(int keyCode) {
        held.remove(keyCode);
    }

    public boolean isHeld(Action action) {
        return held.stream().anyMatch(action::matches);
    }

    public boolean wasPressed(Action action) {
        return pressed.stream().anyMatch(action::matches);
    }

    /** @return -1 (gauche), 0 ou +1 (droite). */
    public int horizontal() {
        return (isHeld(Action.RIGHT) ? 1 : 0) - (isHeld(Action.LEFT) ? 1 : 0);
    }

    /** À appeler à la fin de chaque image. */
    public void endFrame() {
        pressed.clear();
    }

    /** Oublie toutes les touches (perte de focus de la fenêtre). */
    public void reset() {
        held.clear();
        pressed.clear();
    }
}
