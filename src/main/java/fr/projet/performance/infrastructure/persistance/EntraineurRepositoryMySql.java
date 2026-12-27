package fr.projet.performance.infrastructure.persistance;

import fr.projet.performance.domaine.entraineur.Entraineur;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import fr.projet.performance.domaine.entraineur.EntraineurRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EntraineurRepositoryMySql implements EntraineurRepository {

    private final EntraineurJpaRepository jpa;

    public EntraineurRepositoryMySql(EntraineurJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void sauvegarder(Entraineur e) {
        jpa.save(new EntraineurJpa(e.id().toString(), e.nom()));
    }

    @Override
    public Optional<Entraineur> trouverParId(EntraineurId id) {
        return jpa.findById(id.toString()).map(this::versDomaine);
    }

    @Override
    public List<Entraineur> trouverTous() {
        return jpa.findAllByOrderByNom().stream().map(this::versDomaine).toList();
    }

    private Entraineur versDomaine(EntraineurJpa ligne) {
        return Entraineur.reconstituer(EntraineurId.de(ligne.getId()), ligne.getNom());
    }
}
