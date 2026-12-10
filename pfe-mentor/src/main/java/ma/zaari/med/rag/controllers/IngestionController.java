package ma.zaari.med.rag.controllers;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import ma.zaari.med.rag.services.IngestionService;
import ma.zaari.med.rag.services.ReportStorageService;

@RestController
@RequestMapping("api/ingest")
public class IngestionController {

	
    private IngestionService ingestionService;
    private ReportStorageService storage;

	public IngestionController(IngestionService ingestionService, ReportStorageService storage) {
		this.ingestionService = ingestionService;
		this.storage = storage;
	}
	   
	   

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public List<IngestionService.Result> ingest(@RequestParam("files") List<MultipartFile> files)
            throws IOException {
        List<IngestionService.Result> results = new ArrayList<>();
        for (MultipartFile file : files) {
            Resource resource = toResource(file);
            results.add(ingestionService.ingest(resource));
            storage.store(resource.getFilename(), file.getBytes());   // copie conservée pour le téléchargement
        }
        return results;
    }

    @DeleteMapping
    public void remove(@RequestParam("source") String source) {
        ingestionService.remove(source);
        storage.delete(source);
    }

    private static Resource toResource(MultipartFile file) throws IOException {
        String name = Objects.requireNonNullElse(
                StringUtils.getFilename(file.getOriginalFilename()), "inconnu");
        return new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return name;
            }
        };
    }
}

