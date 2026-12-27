package fr.projet.performance.interfaces.api;

import fr.projet.performance.application.ConsulterSuivi;
import fr.projet.performance.application.EnregistrerMesure;
import fr.projet.performance.domaine.alerte.Alerte;
import fr.projet.performance.domaine.seance.Mesure;
import fr.projet.performance.domaine.seance.SeanceId;
import fr.projet.performance.interfaces.api.dto.MesureRequete;
import fr.projet.performance.interfaces.api.dto.ResultatMesureDto;
import fr.projet.performance.interfaces.api.dto.SeanceDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** API de l'acteur secondaire Capteur : UC11, avec UC12 (include) et UC13 (extend). */
@RestController
@RequestMapping("/api/capteur")
@Tag(name = "3. Capteur", description = "Envoi des mesures pendant une séance")
public class CapteurApiController {

    private final EnregistrerMesure enregistrerMesure;
    private final ConsulterSuivi consulter;
    private final ConvertisseurDto dto;
    private final Clock horloge;

    public CapteurApiController(EnregistrerMesure enregistrerMesure, ConsulterSuivi consulter,
                                ConvertisseurDto dto, Clock horloge) {
        this.enregistrerMesure = enregistrerMesure;
        this.consulter = consulter;
        this.dto = dto;
        this.horloge = horloge;
    }

    @GetMapping("/seances-en-cours")
    @Operation(summary = "Séances en cours (pour savoir où envoyer les mesures)")
    public List<SeanceDto> seancesEnCours() {
        return consulter.athletes().stream()
                .flatMap(a -> consulter.seanceEnCours(a.id()).stream())
                .map(dto::seance)
                .toList();
    }

    @PostMapping("/seances/{seanceId}/mesures")
    @Operation(summary = "UC11 – Enregistrer une mesure",
            description = "Vérifie toujours les seuils (UC12) et génère une alerte si un seuil est dépassé (UC13). "
                    + "Types : DISTANCE (km cumulés), VITESSE (km/h), FREQUENCE_CARDIAQUE (bpm).")
    public ResponseEntity<ResultatMesureDto> enregistrer(@PathVariable UUID seanceId,
                                                         @Valid @RequestBody MesureRequete requete) {
        Instant instant = requete.instant() != null ? requete.instant() : horloge.instant();
        Optional<Alerte> alerte = enregistrerMesure.executer(new SeanceId(seanceId),
                new Mesure(requete.type(), requete.valeur(), instant));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ResultatMesureDto(true, alerte.isPresent(), alerte.map(dto::alerte).orElse(null)));
    }
}
