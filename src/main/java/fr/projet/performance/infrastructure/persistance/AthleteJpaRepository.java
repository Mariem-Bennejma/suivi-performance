package fr.projet.performance.infrastructure.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AthleteJpaRepository extends JpaRepository<AthleteJpa, String> {
    List<AthleteJpa> findByEntraineurIdOrderByNom(String entraineurId);
    List<AthleteJpa> findAllByOrderByNom();
}
