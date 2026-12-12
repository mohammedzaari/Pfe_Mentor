package ma.zaari.med.rag.controllers;

import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import ma.zaari.med.rag.services.AiErrors;

/** Renvoie toujours {"message": "..."} pour que le front affiche la vraie cause de l'erreur. */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handle(RuntimeException e) {
        // Erreurs "normales" (400, 404, 413, 415...) : on garde leur code HTTP
        if (e instanceof ErrorResponse er) {
            String detail = er.getBody().getDetail();
            return ResponseEntity.status(er.getStatusCode())
                    .body(Map.of("message", detail != null ? detail : "Requête invalide"));
        }
        // Quota gratuit de l'API d'IA dépassé (429) ou service momentanément surchargé (503)
        if (AiErrors.isQuotaOrOverload(e)) {
            log.warn("Quota ou surcharge de l'API d'IA : {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("message", "Le service d'IA gratuit est momentanément saturé (quota ou surcharge). Réessayez dans une minute."));
        }
        // Autres : le plus souvent l'API d'IA (clé invalide, réseau) ou PostgreSQL injoignable
        log.error("Erreur non gérée", e);
        Throwable root = e;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        String cause = Objects.toString(root.getMessage(), root.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Traitement impossible (API d'IA ou base de données injoignable ? clé GEMINI_API_KEY valide ?) : " + cause));
    }
}
