package tn.enicar.skycourier.core;

import java.nio.file.Path;

/**
 * Emplacement des fichiers du joueur : {@code ~/.sky-courier/<nom>}, ou le chemin donné par une
 * propriété système (les tests s'en servent pour ne jamais toucher aux vrais fichiers).
 */
final class UserFiles {

    private UserFiles() {
    }

    static Path resolve(String property, String fileName) {
        String custom = System.getProperty(property);
        Path file = custom != null
                ? Path.of(custom)
                : Path.of(System.getProperty("user.home"), ".sky-courier", fileName);
        return file.toAbsolutePath();
    }
}
