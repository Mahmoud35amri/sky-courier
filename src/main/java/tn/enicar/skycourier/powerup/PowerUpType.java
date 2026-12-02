package tn.enicar.skycourier.powerup;

import java.awt.Color;
import java.util.Arrays;
import java.util.Optional;

/**
 * Les power-ups disponibles. Chaque constante sait créer le décorateur correspondant
 * ({@link #wrap}) : ajouter un power-up = une constante + une classe décorateur,
 * sans toucher au joueur (principe ouvert/fermé).
 */
public enum PowerUpType {

    SPEED_BOOST('B', "Vitesse", 6.0, new Color(6, 214, 160)) {
        @Override
        public PowerUpDecorator wrap(PlayerAbilities inner, double now) {
            return new SpeedBoost(inner, now);
        }
    },
    SHIELD('S', "Bouclier", 10.0, new Color(76, 201, 240)) {
        @Override
        public PowerUpDecorator wrap(PlayerAbilities inner, double now) {
            return new Shield(inner, now);
        }
    },
    BLASTER('G', "Blaster", 10.0, new Color(255, 159, 28)) {
        @Override
        public PowerUpDecorator wrap(PlayerAbilities inner, double now) {
            return new Blaster(inner, now);
        }
    },
    DOUBLE_JUMP('J', "Double saut", 10.0, new Color(199, 125, 255)) {
        @Override
        public PowerUpDecorator wrap(PlayerAbilities inner, double now) {
            return new DoubleJump(inner, now);
        }
    };

    private final char symbol;
    private final String displayName;
    private final double duration;
    private final Color color;

    PowerUpType(char symbol, String displayName, double duration, Color color) {
        this.symbol = symbol;
        this.displayName = displayName;
        this.duration = duration;
        this.color = color;
    }

    /** Enveloppe les capacités actuelles dans le décorateur de ce type. */
    public abstract PowerUpDecorator wrap(PlayerAbilities inner, double now);

    /** @return le type associé à un caractère de carte ({@code B}, {@code S}, {@code G}, {@code J}). */
    public static Optional<PowerUpType> fromSymbol(char symbol) {
        return Arrays.stream(values()).filter(t -> t.symbol == symbol).findFirst();
    }

    public char getSymbol() {
        return symbol;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getDuration() {
        return duration;
    }

    public Color getColor() {
        return color;
    }
}
