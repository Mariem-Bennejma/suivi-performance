package fr.projet.performance.infrastructure.config;

import fr.projet.performance.application.DefinirSeuil;
import fr.projet.performance.application.EnregistrerMesure;
import fr.projet.performance.application.FixerObjectif;
import fr.projet.performance.application.TerminerSeance;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteRepository;
import fr.projet.performance.domaine.entraineur.Entraineur;
import fr.projet.performance.domaine.entraineur.EntraineurRepository;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.Seance;
import fr.projet.performance.domaine.seance.SeanceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Random;

/**
 * Remplit la base au premier lancement (si elle est vide) : 2 entraîneurs, 3 athlètes,
 * des seuils, des objectifs et des séances passées. Tout passe par les cas d'utilisation,
 * donc les règles métier et les alertes s'appliquent aussi à ces données.
 */
@Component
@ConditionalOnProperty(name = "demo.donnees", havingValue = "true", matchIfMissing = true)
public class DonneesDeDemo implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DonneesDeDemo.class);

    private final EntraineurRepository entraineurs;
    private final AthleteRepository athletes;
    private final SeanceRepository seances;
    private final DefinirSeuil definirSeuil;
    private final FixerObjectif fixerObjectif;
    private final EnregistrerMesure enregistrerMesure;
    private final TerminerSeance terminerSeance;
    private final Clock horloge;
    private final Random hasard = new Random(42);

    public DonneesDeDemo(EntraineurRepository entraineurs, AthleteRepository athletes, SeanceRepository seances,
                         DefinirSeuil definirSeuil, FixerObjectif fixerObjectif,
                         EnregistrerMesure enregistrerMesure, TerminerSeance terminerSeance, Clock horloge) {
        this.entraineurs = entraineurs;
        this.athletes = athletes;
        this.seances = seances;
        this.definirSeuil = definirSeuil;
        this.fixerObjectif = fixerObjectif;
        this.enregistrerMesure = enregistrerMesure;
        this.terminerSeance = terminerSeance;
        this.horloge = horloge;
    }

    @Override
    public void run(String... args) {
        if (!entraineurs.trouverTous().isEmpty()) {
            return;                                                    // base déjà remplie
        }
        LOG.info("Base vide : création des données de démonstration…");

        Entraineur leila = Entraineur.inscrire("Leïla Mansour");
        Entraineur marc = Entraineur.inscrire("Marc Dupont");
        entraineurs.sauvegarder(leila);
        entraineurs.sauvegarder(marc);

        Athlete sara = Athlete.inscrire("Sara Benali", leila.id());
        Athlete youssef = Athlete.inscrire("Youssef Amrani", leila.id());
        Athlete ines = Athlete.inscrire("Inès Morel", marc.id());
        athletes.sauvegarder(sara);
        athletes.sauvegarder(youssef);
        athletes.sauvegarder(ines);

        LocalDate aujourdhui = LocalDate.now(horloge);

        definirSeuil.executer(leila.id(), sara.id(), TypeMetrique.FREQUENCE_CARDIAQUE, 60, 180);
        definirSeuil.executer(leila.id(), sara.id(), TypeMetrique.VITESSE, 4, 18);
        fixerObjectif.executer(leila.id(), sara.id(), TypeMetrique.DISTANCE, 10, aujourdhui.plusDays(30));
        fixerObjectif.executer(leila.id(), sara.id(), TypeMetrique.VITESSE, 11.5, aujourdhui.plusDays(45));
        fixerObjectif.executer(leila.id(), sara.id(), TypeMetrique.FREQUENCE_CARDIAQUE, 145, aujourdhui.plusDays(60));

        definirSeuil.executer(leila.id(), youssef.id(), TypeMetrique.FREQUENCE_CARDIAQUE, 60, 175);
        fixerObjectif.executer(leila.id(), youssef.id(), TypeMetrique.DISTANCE, 15, aujourdhui.plusDays(60));

        definirSeuil.executer(marc.id(), ines.id(), TypeMetrique.FREQUENCE_CARDIAQUE, 60, 185);
        fixerObjectif.executer(marc.id(), ines.id(), TypeMetrique.VITESSE, 13, aujourdhui.plusDays(40));

        // Sara progresse : plus de distance, cœur plus calme
        double[] distancesSara = {5.0, 5.8, 6.5, 7.2, 8.0, 8.6};
        int[] minutesSara = {32, 36, 39, 42, 46, 48};
        int[] fcSara = {162, 158, 155, 152, 149, 147};
        for (int i = 0; i < distancesSara.length; i++) {
            creerSeancePassee(sara, 18 - 3 * i, distancesSara[i], minutesSara[i], fcSara[i], i == 1);
        }
        creerSeancePassee(youssef, 10, 9.0, 50, 150, false);
        creerSeancePassee(youssef, 6, 10.5, 57, 149, true);
        creerSeancePassee(youssef, 2, 12.0, 64, 146, false);
        creerSeancePassee(ines, 5, 7.0, 34, 155, false);

        LOG.info("Données de démonstration créées.");
    }

    private void creerSeancePassee(Athlete athlete, int ilYaJours, double distanceKm, int minutes,
                                   int fcMoyenne, boolean avecPic) {
        Instant debut = horloge.instant().minus(Duration.ofDays(ilYaJours)).minus(Duration.ofHours(2));
        Seance seance = Seance.demarrer(athlete.id(), debut);
        seances.sauvegarder(seance);

        int pas = 4;                                                   // une mesure toutes les 4 minutes
        for (int pasCourant = pas; pasCourant < minutes + pas; pasCourant += pas) {
            int m = Math.min(pasCourant, minutes);                     // la dernière mesure tombe à la fin
            Instant t = debut.plus(Duration.ofMinutes(m));
            double distance = Math.round(distanceKm * m / minutes * 100) / 100.0;
            double vitesse = Math.round((distanceKm / minutes * 60 + hasard.nextGaussian() * 0.6) * 100) / 100.0;
            double fc = fcMoyenne + hasard.nextInt(11) - 5;
            if (avecPic && m == 4 * pas) fc = 186;                     // déclenche une alerte
            enregistrerMesure.executer(seance.id(), new Mesure(TypeMetrique.DISTANCE, distance, t));
            enregistrerMesure.executer(seance.id(), new Mesure(TypeMetrique.VITESSE, Math.max(0, vitesse), t));
            enregistrerMesure.executer(seance.id(), new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, fc, t));
        }
        terminerSeance.executer(seance.id(), athlete.id(), debut.plus(Duration.ofMinutes(minutes)));
    }
}
