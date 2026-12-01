package tn.enicar.skycourier.core;

import java.awt.event.KeyEvent;

/**
 * Actions du jeu et touches associées (claviers QWERTY et AZERTY).
 */
public enum Action {
    LEFT(KeyEvent.VK_LEFT, KeyEvent.VK_A, KeyEvent.VK_Q),
    RIGHT(KeyEvent.VK_RIGHT, KeyEvent.VK_D),
    UP(KeyEvent.VK_UP, KeyEvent.VK_W, KeyEvent.VK_Z),
    DOWN(KeyEvent.VK_DOWN, KeyEvent.VK_S),
    JUMP(KeyEvent.VK_SPACE, KeyEvent.VK_UP, KeyEvent.VK_W, KeyEvent.VK_Z),
    FIRE(KeyEvent.VK_X, KeyEvent.VK_CONTROL),
    PAUSE(KeyEvent.VK_ESCAPE, KeyEvent.VK_P),
    CONFIRM(KeyEvent.VK_ENTER),
    MENU(KeyEvent.VK_M);

    private final int[] keyCodes;

    Action(int... keyCodes) {
        this.keyCodes = keyCodes;
    }

    boolean matches(int keyCode) {
        for (int code : keyCodes) {
            if (code == keyCode) {
                return true;
            }
        }
        return false;
    }
}
