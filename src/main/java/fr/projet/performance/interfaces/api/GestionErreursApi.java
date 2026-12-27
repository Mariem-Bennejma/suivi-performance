package fr.projet.performance.interfaces.api;

import fr.projet.performance.domaine.IntrouvableException;
import fr.projet.performance.domaine.RegleMetierException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Transforme les exceptions en réponses JSON claires (format standard RFC 9457 « ProblemDetail ») :
 *   400 données invalides · 404 introuvable · 409 règle métier non respectée · 500 erreur technique.
 */
@RestControllerAdvice
public class GestionErreursApi {

    private static final Logger LOG = LoggerFactory.getLogger(GestionErreursApi.class);

    @ExceptionHandler(RegleMetierException.class)
    public ProblemDetail regleMetier(RegleMetierException e) {
        return probleme(HttpStatus.CONFLICT, "Règle métier non respectée", e.getMessage());
    }

    @ExceptionHandler(IntrouvableException.class)
    public ProblemDetail introuvable(IntrouvableException e) {
        return probleme(HttpStatus.NOT_FOUND, "Introuvable", e.getMessage());
    }

    /** @Valid a échoué : on renvoie la liste des champs en erreur. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException e) {
        Map<String, String> champs = new LinkedHashMap<>();
        for (FieldError erreur : e.getBindingResult().getFieldErrors()) {
            champs.putIfAbsent(erreur.getField(), erreur.getDefaultMessage());
        }
        ProblemDetail p = probleme(HttpStatus.BAD_REQUEST, "Données invalides", "Certains champs ne sont pas valides");
        p.setProperty("champs", champs);
        return p;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail jsonIllisible(HttpMessageNotReadableException e) {
        return probleme(HttpStatus.BAD_REQUEST, "JSON invalide",
                "Le corps de la requête est mal formé, ou un type de métrique est inconnu "
                        + "(valeurs possibles : DISTANCE, VITESSE, FREQUENCE_CARDIAQUE)");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail parametreInvalide(MethodArgumentTypeMismatchException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Paramètre invalide",
                "Valeur invalide pour « " + e.getName() + " » : " + e.getValue());
    }

    @ExceptionHandler(DataAccessException.class)
    public ProblemDetail baseDeDonnees(DataAccessException e) {
        LOG.error("Erreur base de données", e);
        return probleme(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur base de données",
                "L'opération n'a pas pu être enregistrée, réessayez.");
    }

    private static ProblemDetail probleme(HttpStatus statut, String titre, String detail) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(statut, detail);
        p.setTitle(titre);
        return p;
    }
}
