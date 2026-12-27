package fr.projet.performance.domaine.athlete;

import java.util.Objects;
import java.util.UUID;

public record AthleteId(UUID valeur) {
    public AthleteId {
        Objects.requireNonNull(valeur);
    }
    public static AthleteId nouveau() { return new AthleteId(UUID.randomUUID()); }
    public static AthleteId de(String texte) { return new AthleteId(UUID.fromString(texte)); }
    @Override public String toString() { return valeur.toString(); }
}
