package tn.enicar.skycourier.core;

/**
 * Niveau de difficulté réglable dans l'écran Options : il fixe le nombre de vies.
 */
public enum Difficulty {
    EASY("Facile", 5),
    NORMAL("Normal", 3),
    HARD("Difficile", 1);

    private final String label;
    private final int lives;

    Difficulty(String label, int lives) {
        this.label = label;
        this.lives = lives;
    }

    public String getLabel() {
        return label;
    }

    public int getLives() {
        return lives;
    }

    public Difficulty next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public Difficulty previous() {
        return values()[(ordinal() + values().length - 1) % values().length];
    }
}
