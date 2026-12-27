package fr.projet.performance.domaine.athlete;

import java.util.Objects;
import java.util.UUID;

public record ObjectifId(UUID valeur) {
    public ObjectifId {
        Objects.requireNonNull(valeur);
    }
    public static ObjectifId nouveau() { return new ObjectifId(UUID.randomUUID()); }
    public static ObjectifId de(String texte) { return new ObjectifId(UUID.fromString(texte)); }
    @Override public String toString() { return valeur.toString(); }
}
