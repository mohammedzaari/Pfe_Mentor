package ma.zaari.med.rag.services;


import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import ma.zaari.med.rag.indexing.ChunkEnricher;
import ma.zaari.med.rag.indexing.DocumentLoader;

/**
 * Orchestrateur : lecture, découpage, enrichissement, stockage.
 * Il ne dépend que d'abstractions (DocumentLoader, DocumentTransformer, ChunkEnricher,
 * VectorStore) et n'est pas modifié quand on ajoute un format ou une métadonnée.
 * La vectorisation est faite par le VectorStore (EmbeddingModel bge-m3) pendant add().
 */
@Service
public class IngestionServiceDefault implements IngestionService{

  
    private static final Logger log = LoggerFactory.getLogger(IngestionServiceDefault.class);

    private final List<DocumentLoader> loaders;
    private final DocumentTransformer chunker;
    private final List<ChunkEnricher> enrichers;
    private final VectorStore vectorStore;

    public IngestionServiceDefault(List<DocumentLoader> loaders,
                            @Qualifier("chunker") DocumentTransformer chunker,
                            List<ChunkEnricher> enrichers,
                            VectorStore vectorStore) {
        this.loaders = loaders;
        this.chunker = chunker;
        this.enrichers = enrichers;
        this.vectorStore = vectorStore;
    }

    public Result ingest(Resource file) {
        String name = Objects.requireNonNullElse(file.getFilename(), "inconnu");

        DocumentLoader loader = loaders.stream()
                .filter(l -> l.supports(name))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Format non pris en charge : " + name));

        List<Document> chunks = chunker.apply(loader.load(file));
        for (ChunkEnricher enricher : enrichers) {
            chunks = enricher.enrich(chunks, name);
        }
        if (chunks.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Aucun texte exploitable dans " + name + " (PDF scanné ?)");
        }

        remove(name);                 // remplace l'ancienne version du fichier
        vectorStore.add(chunks);
        log.info("{} indexé : {} chunks", name, chunks.size());
        return new Result(name, chunks.size());
    }

    public void remove(String source) {
        vectorStore.delete(new FilterExpressionBuilder().eq("source", source).build());
    }
}
