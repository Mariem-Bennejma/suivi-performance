package fr.projet.performance.infrastructure.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlerteJpaRepository extends JpaRepository<AlerteJpa, String> {
    List<AlerteJpa> findByAthleteIdOrderByHorodatageDesc(String athleteId);
    long countByAthleteIdAndLueFalse(String athleteId);
}
