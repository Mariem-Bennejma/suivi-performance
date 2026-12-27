package fr.projet.performance.infrastructure.persistance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EntraineurJpaRepository extends JpaRepository<EntraineurJpa, String> {
    List<EntraineurJpa> findAllByOrderByNom();
}
