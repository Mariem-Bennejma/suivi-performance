package fr.projet.performance.interfaces.api;

import fr.projet.performance.application.ConsulterSuivi;
import fr.projet.performance.application.DefinirSeuil;
import fr.projet.performance.application.FixerObjectif;
import fr.projet.performance.application.InscrireEntraineur;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import fr.projet.performance.domaine.metrique.TypeMetrique;
import fr.projet.performance.interfaces.api.dto.AnalyseDto;
import fr.projet.performance.interfaces.api.dto.AthleteDto;
import fr.projet.performance.interfaces.api.dto.AthleteResumeDto;
import fr.projet.performance.interfaces.api.dto.NouvelEntraineurRequete;
import fr.projet.performance.interfaces.api.dto.ObjectifRequete;
import fr.projet.performance.interfaces.api.dto.PersonneDto;
import fr.projet.performance.interfaces.api.dto.SeuilRequete;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * API de l'acteur Entraîneur : UC7 à UC10.
 * L'entraîneur est dans l'URL : chaque appel vérifie qu'il suit bien l'athlète (règle R12).
 */
@RestController
@RequestMapping("/api/entraineurs")
@Tag(name = "2. Entraîneur", description = "Analyse des athlètes, seuils et objectifs")
public class EntraineurApiController {

    private final ConsulterSuivi consulter;
    private final InscrireEntraineur inscrireEntraineur;
    private final DefinirSeuil definirSeuil;
    private final FixerObjectif fixerObjectif;
    private final ConvertisseurDto dto;

    public EntraineurApiController(ConsulterSuivi consulter, InscrireEntraineur inscrireEntraineur,
                                   DefinirSeuil definirSeuil, FixerObjectif fixerObjectif, ConvertisseurDto dto) {
        this.consulter = consulter;
        this.inscrireEntraineur = inscrireEntraineur;
        this.definirSeuil = definirSeuil;
        this.fixerObjectif = fixerObjectif;
        this.dto = dto;
    }

    @GetMapping
    @Operation(summary = "Lister les entraîneurs")
    public List<PersonneDto> lister() {
        return consulter.entraineurs().stream().map(dto::personne).toList();
    }

    @PostMapping
    @Operation(summary = "Inscrire un entraîneur")
    public ResponseEntity<PersonneDto> inscrire(@Valid @RequestBody NouvelEntraineurRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dto.personne(inscrireEntraineur.executer(requete.nom())));
    }

    @GetMapping("/{entraineurId}/athletes")
    @Operation(summary = "Lister ses athlètes avec leurs alertes non lues")
    public List<AthleteResumeDto> athletes(@PathVariable UUID entraineurId) {
        EntraineurId id = new EntraineurId(entraineurId);
        consulter.entraineur(id);                                 // 404 si l'entraîneur n'existe pas
        return consulter.athletesDe(id).stream()
                .map(a -> new AthleteResumeDto(a.id().toString(), a.nom(),
                        consulter.historique(a.id()).size(),
                        consulter.seanceEnCours(a.id()).isPresent(),
                        consulter.nombreAlertesNonLues(a.id())))
                .toList();
    }

    @GetMapping("/{entraineurId}/athletes/{athleteId}/analyse")
    @Operation(summary = "UC7 + UC8 – Analyser un athlète : historique, progression, alertes, séance en cours")
    public AnalyseDto analyser(@PathVariable UUID entraineurId, @PathVariable UUID athleteId) {
        Athlete athlete = consulter.athleteSuiviPar(new EntraineurId(entraineurId), new AthleteId(athleteId)); // R12
        return new AnalyseDto(
                dto.athlete(athlete),
                consulter.seanceEnCours(athlete.id()).map(dto::seanceDetail).orElse(null),
                consulter.progression(athlete.id()).stream().map(dto::progression).toList(),
                consulter.historique(athlete.id()).stream().map(dto::seance).toList(),
                consulter.alertesNonLues(athlete.id()).stream().map(dto::alerte).toList());
    }

    @PutMapping("/{entraineurId}/athletes/{athleteId}/seuils/{type}")
    @Operation(summary = "UC10 – Définir un seuil", description = "Remplace le seuil existant du même type (R8). 409 si min ≥ max ou si l'athlète n'est pas suivi (R9).")
    public AthleteDto definirSeuil(@PathVariable UUID entraineurId, @PathVariable UUID athleteId,
                                   @PathVariable TypeMetrique type, @Valid @RequestBody SeuilRequete requete) {
        AthleteId aid = new AthleteId(athleteId);
        definirSeuil.executer(new EntraineurId(entraineurId), aid, type, requete.min(), requete.max());
        return dto.athlete(consulter.athlete(aid));
    }

    @PostMapping("/{entraineurId}/athletes/{athleteId}/objectifs")
    @Operation(summary = "UC9 – Définir un objectif", description = "409 si l'échéance n'est pas dans le futur (R10) ou si l'athlète n'est pas suivi (R9).")
    public ResponseEntity<AthleteDto> fixerObjectif(@PathVariable UUID entraineurId, @PathVariable UUID athleteId,
                                                    @Valid @RequestBody ObjectifRequete requete) {
        AthleteId aid = new AthleteId(athleteId);
        fixerObjectif.executer(new EntraineurId(entraineurId), aid, requete.type(), requete.valeurCible(), requete.echeance());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto.athlete(consulter.athlete(aid)));
    }
}
