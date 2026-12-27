package fr.projet.performance.infrastructure.persistance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeuilJpaRepository extends JpaRepository<SeuilJpa, Long> {
    List<SeuilJpa> findByAthleteId(String athleteId);

    /** DELETE exécuté tout de suite (avant les nouveaux INSERT), pour respecter la contrainte UNIQUE. */
    @Modifying
    @Query("delete from SeuilJpa s where s.athleteId = :athleteId")
    void supprimerTousDe(@Param("athleteId") String athleteId);
}
