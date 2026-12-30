package tn.enicar.skycourier.enemy;

import java.util.Arrays;
import java.util.Optional;

/**
 * Types d'ennemis connus de la fabrique, avec leur caractère dans les cartes de niveau.
 */
public enum EnemyType {
    CRAWLER('w'),
    DRONE('d'),
    HUNTER('h'),
    WARDEN('W');

    private final char symbol;

    EnemyType(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    public static Optional<EnemyType> fromSymbol(char symbol) {
        return Arrays.stream(values()).filter(t -> t.symbol == symbol).findFirst();
    }
}
