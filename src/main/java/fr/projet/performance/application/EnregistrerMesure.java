package fr.projet.performance.application;

import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.alerte.Alerte;
import fr.projet.performance.domaine.alerte.AlerteRepository;
import fr.projet.performance.domaine.alerte.VerificateurDeSeuils;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.evenement.PublieurEvenements;
import fr.projet.performance.domaine.evenement.SeuilDepasse;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.Seance;
import fr.projet.performance.domaine.seance.SeanceId;
import fr.projet.performance.domaine.seance.SeanceRepository;

import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * UC11 – Enregistrer une mesure (acteur : Capteur)
 *   <<include>> UC12 – Vérifier les seuils
 *   <<extend>>  UC13 – Générer une alerte [seuil dépassé]
 */
public class EnregistrerMesure {

    private final SeanceRepository seances;
    private final AthleteRepository athletes;
    private final AlerteRepository alertes;
    private final PublieurEvenements publieur;
    private final VerificateurDeSeuils verificateur = new VerificateurDeSeuils();

    public EnregistrerMesure(SeanceRepository seances, AthleteRepository athletes,
                             AlerteRepository alertes, PublieurEvenements publieur) {
        this.seances = seances;
        this.athletes = athletes;
        this.alertes = alertes;
        this.publieur = publieur;
    }

    /** @return l'alerte générée, s'il y en a une. */
    @Transactional
    public Optional<Alerte> executer(SeanceId seanceId, Mesure mesure) {
        Seance seance = seances.trouverParId(seanceId)
                .orElseThrow(() -> new IntrouvableException("Séance introuvable"));
        seance.enregistrer(mesure);                                              // UC11 (R2, R3)
        seances.sauvegarder(seance);
        publieur.publierTous(seance.extraireEvenements());

        Athlete athlete = athletes.trouverParId(seance.athleteId())
                .orElseThrow(() -> new IntrouvableException("Athlète introuvable"));
        Optional<Alerte> alerte = verificateur.verifier(                          // UC12
                athlete.id(), seanceId, mesure, athlete.seuils());
        alerte.ifPresent(a -> {                                                   // UC13
            alertes.sauvegarder(a);
            publieur.publier(new SeuilDepasse(seanceId, athlete.id(), mesure, a.seuil()));
        });
        return alerte;
    }
}
