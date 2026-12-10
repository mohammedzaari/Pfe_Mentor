package ma.zaari.med.rag.indexing;


import java.util.List;

import org.springframework.ai.document.Document;

/**
 * Point d'extension n°2 : ajouter une métadonnée (chapitre, année, filière...) =
 * déclarer un nouveau bean ChunkEnricher. L'ordre d'exécution vient de @Order.
 */
@FunctionalInterface
public interface ChunkEnricher {

    List<Document> enrich(List<Document> chunks, String source);
}
