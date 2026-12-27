package fr.projet.performance.interfaces.api;

import fr.projet.performance.domaine.alerte.Alerte;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.Objectif;
import fr.projet.performance.domaine.athlete.Seuil;
import fr.projet.performance.domaine.entraineur.Entraineur;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.domaine.progression.LigneProgression;
import fr.projet.performance.domaine.seance.BilanDeSeance;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.Seance;
import fr.projet.performance.interfaces.api.dto.AlerteDto;
import fr.projet.performance.interfaces.api.dto.AthleteDto;
import fr.projet.performance.interfaces.api.dto.BilanDto;
import fr.projet.performance.interfaces.api.dto.MesureDto;
import fr.projet.performance.interfaces.api.dto.ObjectifDto;
import fr.projet.performance.interfaces.api.dto.PersonneDto;
import fr.projet.performance.interfaces.api.dto.ProgressionDto;
import fr.projet.performance.interfaces.api.dto.SeanceDetailDto;
import fr.projet.performance.interfaces.api.dto.SeanceDto;
import fr.projet.performance.interfaces.api.dto.SeuilDto;
import org.springframework.stereotype.Component;

import java.time.Clock;

/**
 * Les objets du domaine ne sortent jamais tels quels de l'API :
 * on les convertit en DTO (records) pour ne pas exposer le modèle interne.
 */
@Component
public class ConvertisseurDto {

    private final Clock horloge;

    public ConvertisseurDto(Clock horloge) {
        this.horloge = horloge;
    }

    public PersonneDto personne(Entraineur e) {
        return new PersonneDto(e.id().toString(), e.nom());
    }

    public AthleteDto athlete(Athlete a) {
        return new AthleteDto(a.id().toString(), a.nom(), a.entraineurId().toString(),
                a.seuils().stream().map(this::seuil).toList(),
                a.objectifs().stream().map(this::objectif).toList());
    }

    public SeuilDto seuil(Seuil s) {
        return new SeuilDto(s.type(), s.type().unite().symbole(), s.min(), s.max());
    }

    public ObjectifDto objectif(Objectif o) {
        return new ObjectifDto(o.id().toString(), o.type(), o.type().unite().symbole(), o.valeurCible(),
                o.echeance(), o.estAtteint());
    }

    public SeanceDto seance(Seance s) {
        BilanDeSeance b = s.bilan().orElse(null);
        return new SeanceDto(s.id().toString(), s.athleteId().toString(), s.statut(), s.debut(),
                s.fin().orElse(null), s.duree(horloge.instant()).getSeconds(), s.mesures().size(),
                b == null ? null : new BilanDto(arrondi(b.distanceTotaleKm()), arrondi(b.vitesseMoyenneKmH()),
                        arrondi(b.fcMoyenne()), arrondi(b.fcMax())));
    }

    public SeanceDetailDto seanceDetail(Seance s) {
        return new SeanceDetailDto(seance(s), s.mesures().stream().map(this::mesure).toList());
    }

    public MesureDto mesure(Mesure m) {
        return new MesureDto(m.type(), m.valeur(), m.unite().symbole(), m.instant());
    }

    public AlerteDto alerte(Alerte a) {
        TypeMetrique type = a.mesure().type();
        String unite = type.unite().symbole();
        String message = type.libelle() + " = " + a.mesure().valeur() + " " + unite
                + ", hors du seuil [" + a.seuil().min() + " ; " + a.seuil().max() + "] " + unite;
        return new AlerteDto(a.id().toString(), a.seanceId().toString(), type, a.mesure().valeur(), unite,
                a.seuil().min(), a.seuil().max(), a.mesure().instant(), a.estLue(), message);
    }

    public ProgressionDto progression(LigneProgression l) {
        Objectif o = l.objectif();
        return new ProgressionDto(o.id().toString(), o.type(), o.type().unite().symbole(), o.valeurCible(),
                o.echeance(), l.aDesDonnees() ? arrondi(l.meilleureValeur()) : null, l.pourcentage(), l.atteint());
    }

    private static double arrondi(double v) {
        return Math.round(v * 100) / 100.0;
    }
}
