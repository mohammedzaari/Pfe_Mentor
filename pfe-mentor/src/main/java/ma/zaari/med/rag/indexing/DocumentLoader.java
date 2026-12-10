package ma.zaari.med.rag.indexing;


import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.core.io.Resource;

/** Point d'extension n°1 : un nouveau format = une nouvelle classe @Component. */
public interface DocumentLoader {

    boolean supports(String filename);
    List<Document> load(Resource resource);
}
