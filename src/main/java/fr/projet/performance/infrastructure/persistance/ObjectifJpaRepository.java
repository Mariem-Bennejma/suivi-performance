package fr.projet.performance.infrastructure.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ObjectifJpaRepository extends JpaRepository<ObjectifJpa, String> {
    List<ObjectifJpa> findByAthleteIdOrderByEcheance(String athleteId);
}
