package fr.projet.performance.domaine.alerte;

import java.util.Objects;
import java.util.UUID;

public record AlerteId(UUID valeur) {
    public AlerteId {
        Objects.requireNonNull(valeur);
    }
    public static AlerteId nouveau() { return new AlerteId(UUID.randomUUID()); }
    public static AlerteId de(String texte) { return new AlerteId(UUID.fromString(texte)); }
    @Override public String toString() { return valeur.toString(); }
}
