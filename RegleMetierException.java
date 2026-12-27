package fr.projet.performance.domaine;

/** Levée quand une règle métier (R1 à R12) n'est pas respectée. */
public class RegleMetierException extends RuntimeException {
    public RegleMetierException(String message) {
        super(message);
    }
}
