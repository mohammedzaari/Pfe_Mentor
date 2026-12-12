package ma.zaari.med.rag.indexing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;

import ma.zaari.med.rag.services.IngestionService;



@Component
@ConditionalOnProperty(value="indexing.startup-scan", havingValue="true")
public class FolderIngestionRunner implements ApplicationRunner {

    //private static final Logger log = LoggerFactory.getLogger(FolderIngestionRunner.class);

    private final IngestionService ingestionService;
    private final String folder;

    FolderIngestionRunner(IngestionService ingestionService,
                          @Value("${indexing.folder}") String folder) {
        this.ingestionService = ingestionService;
        this.folder = folder;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        try (Stream<Path> files = Files.list(Path.of(folder))) {
            files.filter(Files::isRegularFile).forEach(path -> {
                try {
                    ingestionService.ingest(new FileSystemResource(path));
                } catch (RuntimeException e) {
                    //log.warn("{} ignoré : {}", path.getFileName(), e.getMessage());
                	System.err.println(e.getMessage());
                }
            });
        }
    }
}