package ma.zaari.med.rag.controllers;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ma.zaari.med.rag.services.ReportStorageService;

/** Liste des rapports du contexte et téléchargement (tout utilisateur connecté). */
@RestController
@RequestMapping("api")
public class ReportController {

    private final ReportStorageService storage;

    public ReportController(ReportStorageService storage) {
        this.storage = storage;
    }

    @GetMapping("sources")
    public List<String> sources() {
        return storage.list();
    }

    @GetMapping("reports/{name:.+}")
    public ResponseEntity<Resource> download(@PathVariable String name) {
        Resource file = storage.load(name);
        MediaType type = name.toLowerCase().endsWith(".pdf")
                ? MediaType.APPLICATION_PDF : MediaType.APPLICATION_OCTET_STREAM;
        return ResponseEntity.ok()
                .contentType(type)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(name, StandardCharsets.UTF_8).build().toString())
                .body(file);
    }
}
