package fr.projet.performance.domaine;

import fr.projet.performance.domaine.alerte.Alerte;
import fr.projet.performance.domaine.alerte.VerificateurDeSeuils;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.Objectif;
import fr.projet.performance.domaine.athlete.Seuil;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.SeanceId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AthleteTest {

    private final EntraineurId coach = EntraineurId.nouveau();
    private final Athlete athlete = Athlete.inscrire("Sara", coach);
    private final LocalDate aujourdhui = LocalDate.of(2026, 11, 23);

    @Test
    void un_seuil_doit_avoir_min_inferieur_a_max() {
        assertThrows(RegleMetierException.class, () -> new Seuil(TypeMetrique.VITESSE, 20, 10));
    }

    @Test
    void seul_l_entraineur_referent_definit_un_seuil() {
        assertThrows(RegleMetierException.class,
                () -> athlete.definirSeuil(EntraineurId.nouveau(), new Seuil(TypeMetrique.VITESSE, 0, 30)));
    }

    @Test
    void un_nouveau_seuil_remplace_l_ancien_du_meme_type() {
        athlete.definirSeuil(coach, new Seuil(TypeMetrique.FREQUENCE_CARDIAQUE, 60, 180));
        athlete.definirSeuil(coach, new Seuil(TypeMetrique.FREQUENCE_CARDIAQUE, 60, 170));
        assertEquals(1, athlete.seuils().size());
        assertEquals(170, athlete.seuilPour(TypeMetrique.FREQUENCE_CARDIAQUE).orElseThrow().max(), 0.001);
    }

    @Test
    void l_echeance_d_un_objectif_doit_etre_dans_le_futur() {
        assertThrows(RegleMetierException.class,
                () -> Objectif.fixer(TypeMetrique.DISTANCE, 10, aujourdhui, aujourdhui));
    }

    @Test
    void une_mesure_hors_seuil_genere_une_alerte() {
        Seuil seuil = new Seuil(TypeMetrique.FREQUENCE_CARDIAQUE, 60, 180);
        Mesure mesure = new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 195, Instant.now());
        Optional<Alerte> alerte = new VerificateurDeSeuils()
                .verifier(athlete.id(), SeanceId.nouveau(), mesure, List.of(seuil));
        assertTrue(alerte.isPresent());
    }

    @Test
    void une_mesure_dans_le_seuil_ne_genere_pas_d_alerte() {
        Seuil seuil = new Seuil(TypeMetrique.FREQUENCE_CARDIAQUE, 60, 180);
        Mesure mesure = new Mesure(TypeMetrique.FREQUENCE_CARDIAQUE, 150, Instant.now());
        assertFalse(new VerificateurDeSeuils()
                .verifier(athlete.id(), SeanceId.nouveau(), mesure, List.of(seuil)).isPresent());
    }
}
