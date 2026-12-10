package ma.zaari.med.rag.services;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Conserve les fichiers originaux dans le dossier d'indexation (indexing.folder)
 * pour pouvoir les lister et les télécharger. Le même dossier est lu au démarrage
 * par FolderIngestionRunner.
 */
@Service
public class ReportStorageService {

    private final Path folder;

    public ReportStorageService(@Value("${indexing.folder}") String folder) throws IOException {
        this.folder = Path.of(folder).toAbsolutePath().normalize();
        Files.createDirectories(this.folder);
    }

    public void store(String name, byte[] content) throws IOException {
        Files.write(resolve(name), content);
    }

    public List<String> list() {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Resource load(String name) {
        Path path = resolve(name);
        if (!Files.isRegularFile(path)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rapport introuvable : " + name);
        }
        return new FileSystemResource(path);
    }

    public void delete(String name) {
        try {
            Files.deleteIfExists(resolve(name));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Refuse les noms qui sortiraient du dossier (../). */
    private Path resolve(String name) {
        Path path = folder.resolve(name).normalize();
        if (!path.startsWith(folder) || path.equals(folder)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nom de fichier invalide");
        }
        return path;
    }
}
