package fr.projet.performance.domaine.alerte;

import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.athlete.Seuil;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.SeanceId;

import java.util.List;
import java.util.Optional;

/**
 * Service du domaine (UC12) : compare une mesure (agrégat Séance)
 * aux seuils (agrégat Athlète). Il a besoin des deux, il ne vit donc dans aucun.
 */
public final class VerificateurDeSeuils {

    public Optional<Alerte> verifier(AthleteId athleteId, SeanceId seanceId, Mesure mesure, List<Seuil> seuils) {
        return seuils.stream()
                .filter(seuil -> seuil.estDepassePar(mesure))                    // R11
                .findFirst()
                .map(seuil -> Alerte.generer(athleteId, seanceId, mesure, seuil));
    }
}
