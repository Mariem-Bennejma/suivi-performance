package fr.projet.performance.domaine;

/** Levée quand un athlète, un entraîneur, une séance ou une alerte n'existe pas. */
public class IntrouvableException extends RuntimeException {
    public IntrouvableException(String message) {
        super(message);
    }
}
