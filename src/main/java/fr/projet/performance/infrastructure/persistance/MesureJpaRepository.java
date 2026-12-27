package fr.projet.performance.infrastructure.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MesureJpaRepository extends JpaRepository<MesureJpa, Long> {
    List<MesureJpa> findBySeanceIdOrderByOrdre(String seanceId);
    long countBySeanceId(String seanceId);
}
