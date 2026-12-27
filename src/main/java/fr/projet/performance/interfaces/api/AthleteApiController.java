package fr.projet.performance.interfaces.api;

import fr.projet.performance.application.ConsulterSuivi;
import fr.projet.performance.application.DemarrerSeance;
import fr.projet.performance.application.InscrireAthlete;
import fr.projet.performance.application.MarquerAlerteLue;
import fr.projet.performance.application.TerminerSeance;
import fr.projet.performance.application.statistiques.LectureStatistiques;
import fr.projet.performance.application.statistiques.StatistiqueSemaine;
import fr.projet.performance.application.statistiques.StatistiquesAthlete;
import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.alerte.AlerteId;
import fr.projet.performance.domaine.athlete.Athlete;
import fr.projet.performance.domaine.athlete.AthleteId;
import fr.projet.performance.domaine.entraineur.EntraineurId;
import fr.projet.performance.domaine.seance.SeanceId;
import fr.projet.performance.interfaces.api.dto.AlerteDto;
import fr.projet.performance.interfaces.api.dto.AthleteDto;
import fr.projet.performance.interfaces.api.dto.NouvelAthleteRequete;
import fr.projet.performance.interfaces.api.dto.ProgressionDto;
import fr.projet.performance.interfaces.api.dto.SeanceDetailDto;
import fr.projet.performance.interfaces.api.dto.SeanceDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** API de l'acteur Athlète : UC1 à UC6. */
@RestController
@RequestMapping("/api/athletes")
@Tag(name = "1. Athlète", description = "Séances, bilans, progression, objectifs et alertes de l'athlète")
public class AthleteApiController {

    private final ConsulterSuivi consulter;
    private final InscrireAthlete inscrireAthlete;
    private final DemarrerSeance demarrerSeance;
    private final TerminerSeance terminerSeance;
    private final MarquerAlerteLue marquerAlerteLue;
    private final LectureStatistiques statistiques;
    private final ConvertisseurDto dto;

    public AthleteApiController(ConsulterSuivi consulter, InscrireAthlete inscrireAthlete,
                                DemarrerSeance demarrerSeance, TerminerSeance terminerSeance,
                                MarquerAlerteLue marquerAlerteLue, LectureStatistiques statistiques,
                                ConvertisseurDto dto) {
        this.consulter = consulter;
        this.inscrireAthlete = inscrireAthlete;
        this.demarrerSeance = demarrerSeance;
        this.terminerSeance = terminerSeance;
        this.marquerAlerteLue = marquerAlerteLue;
        this.statistiques = statistiques;
        this.dto = dto;
    }

    @GetMapping
    @Operation(summary = "Lister les athlètes")
    public List<AthleteDto> lister() {
        return consulter.athletes().stream().map(dto::athlete).toList();
    }

    @PostMapping
    @Operation(summary = "Inscrire un athlète auprès d'un entraîneur")
    public ResponseEntity<AthleteDto> inscrire(@Valid @RequestBody NouvelAthleteRequete requete) {
        Athlete athlete = inscrireAthlete.executer(requete.nom(), new EntraineurId(requete.entraineurId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(dto.athlete(athlete));
    }

    @GetMapping("/{athleteId}")
    @Operation(summary = "UC5 – Consulter un athlète, ses seuils et ses objectifs")
    public AthleteDto consulter(@PathVariable UUID athleteId) {
        return dto.athlete(consulter.athlete(new AthleteId(athleteId)));
    }

    @PostMapping("/{athleteId}/seances")
    @Operation(summary = "UC1 – Démarrer une séance", description = "Règle R1 : refusé (409) si une séance est déjà en cours.")
    public ResponseEntity<SeanceDto> demarrer(@PathVariable UUID athleteId) {
        AthleteId id = new AthleteId(athleteId);
        SeanceId seanceId = demarrerSeance.executer(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto.seance(consulter.seance(seanceId, id)));
    }

    @GetMapping("/{athleteId}/seances/en-cours")
    @Operation(summary = "Voir la séance en cours et ses mesures (204 s'il n'y en a pas)")
    public ResponseEntity<SeanceDetailDto> seanceEnCours(@PathVariable UUID athleteId) {
        return consulter.seanceEnCours(new AthleteId(athleteId))
                .map(s -> ResponseEntity.ok(dto.seanceDetail(s)))
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/{athleteId}/seances/{seanceId}/terminer")
    @Operation(summary = "UC2 – Terminer une séance (inclut UC14 : calcul du bilan)")
    public SeanceDto terminer(@PathVariable UUID athleteId, @PathVariable UUID seanceId) {
        AthleteId id = new AthleteId(athleteId);
        SeanceId sid = new SeanceId(seanceId);
        terminerSeance.executer(sid, id);
        return dto.seance(consulter.seance(sid, id));
    }

    @GetMapping("/{athleteId}/seances/{seanceId}")
    @Operation(summary = "UC3 – Consulter le bilan d'une séance et toutes ses mesures")
    public SeanceDetailDto seance(@PathVariable UUID athleteId, @PathVariable UUID seanceId) {
        return dto.seanceDetail(consulter.seance(new SeanceId(seanceId), new AthleteId(athleteId)));
    }

    @GetMapping("/{athleteId}/historique")
    @Operation(summary = "Historique : bilans des séances terminées, de la plus récente à la plus ancienne")
    public List<SeanceDto> historique(@PathVariable UUID athleteId) {
        return consulter.historique(new AthleteId(athleteId)).stream().map(dto::seance).toList();
    }

    @GetMapping("/{athleteId}/progression")
    @Operation(summary = "UC4 – Consulter sa progression vers chaque objectif")
    public List<ProgressionDto> progression(@PathVariable UUID athleteId) {
        return consulter.progression(new AthleteId(athleteId)).stream().map(dto::progression).toList();
    }

    @GetMapping("/{athleteId}/alertes")
    @Operation(summary = "UC6 – Consulter ses alertes", description = "nonLues=true pour n'avoir que les alertes non lues.")
    public List<AlerteDto> alertes(@PathVariable UUID athleteId,
                                   @RequestParam(defaultValue = "false") boolean nonLues) {
        AthleteId id = new AthleteId(athleteId);
        var alertes = nonLues ? consulter.alertesNonLues(id) : consulter.alertes(id);
        return alertes.stream().map(dto::alerte).toList();
    }

    @PatchMapping("/{athleteId}/alertes/{alerteId}/lue")
    @Operation(summary = "Marquer une alerte comme lue")
    public ResponseEntity<Void> marquerLue(@PathVariable UUID athleteId, @PathVariable UUID alerteId) {
        marquerAlerteLue.executer(new AlerteId(alerteId), new AthleteId(athleteId));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{athleteId}/statistiques")
    @Operation(summary = "Statistiques globales calculées en SQL (vue vue_statistiques_athlete)")
    public StatistiquesAthlete statistiques(@PathVariable UUID athleteId) {
        return statistiques.statistiques(new AthleteId(athleteId))
                .orElseThrow(() -> new IntrouvableException("Athlète introuvable"));
    }

    @GetMapping("/{athleteId}/statistiques/semaines")
    @Operation(summary = "Évolution semaine par semaine (GROUP BY en SQL)")
    public List<StatistiqueSemaine> parSemaine(@PathVariable UUID athleteId) {
        AthleteId id = new AthleteId(athleteId);
        consulter.athlete(id);                                    // 404 si l'athlète n'existe pas
        return statistiques.parSemaine(id);
    }
}
