package ma.zaari.med.rag.repositories;
import java.util.*; import org.springframework.data.jpa.repository.JpaRepository; import ma.zaari.med.rag.entities.DocumentMetadata;
public interface DocumentMetadataRepository extends JpaRepository<DocumentMetadata,Long>{ Optional<DocumentMetadata> findByFilename(String filename); List<DocumentMetadata> findByStatusOrderByCreatedAtDesc(String status); }
