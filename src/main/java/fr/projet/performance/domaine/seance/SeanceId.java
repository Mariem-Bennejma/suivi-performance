package fr.projet.performance.domaine.seance;

import java.util.Objects;
import java.util.UUID;

public record SeanceId(UUID valeur) {
    public SeanceId {
        Objects.requireNonNull(valeur);
    }
    public static SeanceId nouveau() { return new SeanceId(UUID.randomUUID()); }
    public static SeanceId de(String texte) { return new SeanceId(UUID.fromString(texte)); }
    @Override public String toString() { return valeur.toString(); }
}
