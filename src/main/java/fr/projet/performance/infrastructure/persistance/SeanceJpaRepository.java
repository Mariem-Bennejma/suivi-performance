package fr.projet.performance.infrastructure.persistance;

import fr.projet.performance.domaine.seance.StatutSeance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeanceJpaRepository extends JpaRepository<SeanceJpa, String> {
    Optional<SeanceJpa> findFirstByAthleteIdAndStatut(String athleteId, StatutSeance statut);
    List<SeanceJpa> findByStatut(StatutSeance statut);
    List<SeanceJpa> findByAthleteIdAndStatutOrderByDebutDesc(String athleteId, StatutSeance statut);
}
