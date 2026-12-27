package fr.projet.performance.domaine;

import fr.projet.performance.domaine.athlete.Objectif;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.domaine.progression.AnalyseurDeProgression;
import fr.projet.performance.domaine.progression.LigneProgression;
import fr.projet.performance.domaine.seance.BilanDeSeance;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnalyseurDeProgressionTest {

    private final LocalDate aujourdhui = LocalDate.of(2026, 11, 23);
    private final AnalyseurDeProgression analyseur = new AnalyseurDeProgression();
    private final List<BilanDeSeance> historique = List.of(
            new BilanDeSeance(6, 10, 160, 175),
            new BilanDeSeance(8, 11, 150, 170));

    @Test
    void progression_vers_un_objectif_de_distance() {
        Objectif objectif = Objectif.fixer(TypeMetrique.DISTANCE, 10, aujourdhui.plusDays(30), aujourdhui);
        LigneProgression ligne = analyseur.analyser(objectif, historique);
        assertEquals(8, ligne.meilleureValeur(), 0.001);
        assertEquals(80, ligne.pourcentage());
        assertFalse(ligne.atteint());
    }

    @Test
    void pour_la_frequence_cardiaque_plus_bas_est_mieux() {
        Objectif objectif = Objectif.fixer(TypeMetrique.FREQUENCE_CARDIAQUE, 150, aujourdhui.plusDays(30), aujourdhui);
        LigneProgression ligne = analyseur.analyser(objectif, historique);
        assertEquals(150, ligne.meilleureValeur(), 0.001);
        assertEquals(100, ligne.pourcentage());
        assertTrue(ligne.atteint());
    }

    @Test
    void sans_seance_la_progression_est_nulle() {
        Objectif objectif = Objectif.fixer(TypeMetrique.VITESSE, 12, aujourdhui.plusDays(30), aujourdhui);
        LigneProgression ligne = analyseur.analyser(objectif, List.of());
        assertFalse(ligne.aDesDonnees());
        assertEquals(0, ligne.pourcentage());
    }
}
