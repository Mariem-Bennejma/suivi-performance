package fr.projet.performance.domaine.athlete;

import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import fr.projet.performance.domaine.metrique.TypeMetrique;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Racine de l'agrégat Athlète : contient ses seuils (value objects) et ses objectifs (entités).
 * Protège R8 (un seuil par type) et R9 (seul l'entraîneur référent les modifie).
 */
public final class Athlete {

    private final AthleteId id;
    private final String nom;
    private final EntraineurId entraineurId;
    private final Map<TypeMetrique, Seuil> seuils = new EnumMap<>(TypeMetrique.class);
    private final Map<ObjectifId, Objectif> objectifs = new LinkedHashMap<>();

    private Athlete(AthleteId id, String nom, EntraineurId entraineurId) {
        this.id = Objects.requireNonNull(id);
        this.entraineurId = Objects.requireNonNull(entraineurId);
        if (nom == null || nom.isBlank()) throw new RegleMetierException("Le nom de l'athlète est obligatoire");
        this.nom = nom.trim();
    }

    public static Athlete inscrire(String nom, EntraineurId entraineurId) {
        return new Athlete(AthleteId.nouveau(), nom, entraineurId);
    }

    public static Athlete reconstituer(AthleteId id, String nom, EntraineurId entraineurId,
                                       List<Seuil> seuils, List<Objectif> objectifs) {
        Athlete athlete = new Athlete(id, nom, entraineurId);
        seuils.forEach(s -> athlete.seuils.put(s.type(), s));
        objectifs.forEach(o -> athlete.objectifs.put(o.id(), o));
        return athlete;
    }

    /** Définir un seuil (UC10). */
    public void definirSeuil(EntraineurId auteur, Seuil seuil) {
        verifierEntraineurReferent(auteur);                                       // R9
        Objects.requireNonNull(seuil);
        seuils.put(seuil.type(), seuil);                                          // R8 : remplace l'ancien
    }

    /** Définir un objectif (UC9). */
    public void fixerObjectif(EntraineurId auteur, Objectif objectif) {
        verifierEntraineurReferent(auteur);                                       // R9
        Objects.requireNonNull(objectif);
        objectifs.put(objectif.id(), objectif);
    }

    /** @return vrai si l'objectif vient de passer à « atteint ». */
    public boolean marquerObjectifAtteint(ObjectifId objectifId) {
        Objectif objectif = objectifs.get(objectifId);
        if (objectif == null || objectif.estAtteint()) return false;
        objectif.marquerAtteint();
        return true;
    }

    public boolean estSuiviPar(EntraineurId entraineur) { return entraineurId.equals(entraineur); }

    private void verifierEntraineurReferent(EntraineurId auteur) {
        if (!estSuiviPar(auteur)) {
            throw new RegleMetierException("Seul l'entraîneur référent de " + nom + " peut modifier ses seuils et objectifs");
        }
    }

    public AthleteId id() { return id; }
    public String nom() { return nom; }
    public EntraineurId entraineurId() { return entraineurId; }
    public List<Seuil> seuils() { return List.copyOf(seuils.values()); }
    public Optional<Seuil> seuilPour(TypeMetrique type) { return Optional.ofNullable(seuils.get(type)); }
    public List<Objectif> objectifs() { return new ArrayList<>(objectifs.values()); }
}
