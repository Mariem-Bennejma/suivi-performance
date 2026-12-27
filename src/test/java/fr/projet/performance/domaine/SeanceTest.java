package fr.projet.performance.domaine;

import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.evenement.SeanceTerminee;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.domaine.seance.BilanDeSeance;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.Seance;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class SeanceTest {

    private final Instant t0 = Instant.parse("2026-11-23T10:00:00Z");
    private final AthleteId athlete = AthleteId.nouveau();

    @Test
    void le_bilan_est_calcule_a_la_fin_de_la_seance() {
        Seance s = Seance.demarrer(athlete, t0);
        s.enregistrer(new Mesure(TypeMetrique.DISTANCE, 5, t0.plusSeconds(1800)));
        s.enregistrer(new Mesure(TypeMetrique.DISTANCE, 10, t0.plusSeconds(3600)));
        s.enregistrer(new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 140, t0.plusSeconds(600)));
        s.enregistrer(new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 160, t0.plusSeconds(1200)));
        s.terminer(t0.plusSeconds(3600));

        BilanDeSeance b = s.bilan().orElseThrow();
        assertEquals(10, b.distanceTotaleKm(), 0.001);
        assertEquals(10, b.vitesseMoyenneKmH(), 0.001);   // 10 km en 1 h
        assertEquals(150, b.fcMoyenne(), 0.001);
        assertEquals(160, b.fcMax(), 0.001);
        assertTrue(s.extraireEvenements().stream().anyMatch(e -> e instanceof SeanceTerminee));
    }

    @Test
    void impossible_d_enregistrer_une_mesure_apres_la_fin() {
        Seance s = Seance.demarrer(athlete, t0);
        s.terminer(t0.plusSeconds(60));
        assertThrows(RegleMetierException.class,
                () -> s.enregistrer(new Mesure(TypeMetrique.VITESSE, 10, t0.plusSeconds(120))));
    }

    @Test
    void une_mesure_avant_le_debut_est_refusee() {
        Seance s = Seance.demarrer(athlete, t0);
        assertThrows(RegleMetierException.class,
                () -> s.enregistrer(new Mesure(TypeMetrique.VITESSE, 10, t0.minusSeconds(1))));
    }

    @Test
    void la_fin_doit_etre_apres_le_debut() {
        Seance s = Seance.demarrer(athlete, t0);
        assertThrows(RegleMetierException.class, () -> s.terminer(t0));
    }

    @Test
    void une_seance_ne_se_termine_qu_une_fois() {
        Seance s = Seance.demarrer(athlete, t0);
        s.terminer(t0.plusSeconds(60));
        assertThrows(RegleMetierException.class, () -> s.terminer(t0.plusSeconds(120)));
    }

    @Test
    void une_valeur_impossible_est_refusee() {
        assertThrows(RegleMetierException.class,
                () -> new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 400, t0));
    }

    @Test
    void la_liste_des_mesures_ne_peut_pas_etre_modifiee_de_l_exterieur() {
        Seance s = Seance.demarrer(athlete, t0);
        assertThrows(UnsupportedOperationException.class,
                () -> s.mesures().add(new Mesure(TypeMetrique.VITESSE, 10, t0)));
    }
}
