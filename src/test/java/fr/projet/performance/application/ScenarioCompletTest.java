package fr.projet.performance.application;

import fr.projet.performance.domaine.RegleMetierException;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.entraineur.Entraineur;
import fr.projet.performance.domaine.evenement.ObjectifAtteint;
import fr.projet.performance.domaine.evenement.SeuilDepasse;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.domaine.seance.BilanDeSeance;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.SeanceId;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

/** Déroule tous les cas d'utilisation de bout en bout, sans base de données. */
class ScenarioCompletTest {

    private final Instant t0 = Instant.parse("2026-11-23T10:00:00Z");
    private final Clock horloge = Clock.fixed(t0, ZoneOffset.UTC);

    private final RepositoriesEnMemoire.Seances seances = new RepositoriesEnMemoire.Seances();
    private final RepositoriesEnMemoire.Athletes athletes = new RepositoriesEnMemoire.Athletes();
    private final RepositoriesEnMemoire.Entraineurs entraineurs = new RepositoriesEnMemoire.Entraineurs();
    private final RepositoriesEnMemoire.Alertes alertes = new RepositoriesEnMemoire.Alertes();
    private final RepositoriesEnMemoire.Publieur publieur = new RepositoriesEnMemoire.Publieur();

    private final DemarrerSeance demarrer = new DemarrerSeance(seances, athletes, publieur, horloge);
    private final EnregistrerMesure enregistrer = new EnregistrerMesure(seances, athletes, alertes, publieur);
    private final TerminerSeance terminer = new TerminerSeance(seances, athletes, publieur, horloge);
    private final DefinirSeuil definirSeuil = new DefinirSeuil(athletes);
    private final FixerObjectif fixerObjectif = new FixerObjectif(athletes, horloge);
    private final MarquerAlerteLue marquerLue = new MarquerAlerteLue(alertes);
    private final ConsulterSuivi consulter = new ConsulterSuivi(athletes, entraineurs, seances, alertes);

    @Test
    void scenario_complet() {
        Entraineur coach = Entraineur.inscrire("Leïla");
        entraineurs.sauvegarder(coach);
        Athlete sara = Athlete.inscrire("Sara", coach.id());
        athletes.sauvegarder(sara);

        // L'entraîneur fixe un seuil et un objectif
        definirSeuil.executer(coach.id(), sara.id(), TypeMetrique.FREQUENCE_CARDIAQUE, 60, 180);
        fixerObjectif.executer(coach.id(), sara.id(), TypeMetrique.DISTANCE, 5, LocalDate.of(2026, 12, 31));

        // L'athlète démarre une séance ; R1 : pas deux séances en même temps
        SeanceId seance = demarrer.executer(sara.id());
        assertThrows(RegleMetierException.class, () -> demarrer.executer(sara.id()));

        // Le capteur envoie des mesures ; la deuxième dépasse le seuil
        assertTrue(enregistrer.executer(seance, new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 150, t0.plusSeconds(60))).isEmpty());
        assertTrue(enregistrer.executer(seance, new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 190, t0.plusSeconds(120))).isPresent());
        enregistrer.executer(seance, new Mesure(TypeMetrique.DISTANCE, 6, t0.plusSeconds(1800)));
        assertEquals(1, consulter.nombreAlertesNonLues(sara.id()));
        assertTrue(publieur.publies.stream().anyMatch(e -> e instanceof SeuilDepasse));

        // L'athlète termine la séance : bilan calculé, objectif atteint
        BilanDeSeance bilan = terminer.executer(seance, sara.id(), t0.plusSeconds(1800));
        assertEquals(6, bilan.distanceTotaleKm(), 0.001);
        assertEquals(12, bilan.vitesseMoyenneKmH(), 0.001);
        assertEquals(1, consulter.historique(sara.id()).size());
        assertTrue(consulter.athlete(sara.id()).objectifs().get(0).estAtteint());
        assertTrue(publieur.publies.stream().anyMatch(e -> e instanceof ObjectifAtteint));

        // L'athlète lit son alerte
        marquerLue.executer(consulter.alertes(sara.id()).get(0).id(), sara.id());
        assertEquals(0, consulter.nombreAlertesNonLues(sara.id()));
    }

    @Test
    void un_entraineur_ne_voit_pas_les_athletes_d_un_autre() {
        Entraineur coach = Entraineur.inscrire("Leïla");
        Entraineur autre = Entraineur.inscrire("Marc");
        Athlete sara = Athlete.inscrire("Sara", coach.id());
        athletes.sauvegarder(sara);
        assertThrows(RegleMetierException.class, () -> consulter.athleteSuiviPar(autre.id(), sara.id()));
        assertThrows(RegleMetierException.class,
                () -> definirSeuil.executer(autre.id(), sara.id(), TypeMetrique.VITESSE, 0, 30));
    }
}
