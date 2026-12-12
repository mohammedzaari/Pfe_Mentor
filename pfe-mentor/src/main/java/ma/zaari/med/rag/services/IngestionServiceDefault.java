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
import org.springframework.beans.factory.annotation.Value;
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
 * La vectorisation est faite par le VectorStore (EmbeddingModel Gemini) pendant add(),
 * par petits lots avec nouvel essai en cas de quota gratuit dépassé (429/503).
 */
@Service
public class IngestionServiceDefault implements IngestionService{

  
    private static final Logger log = LoggerFactory.getLogger(IngestionServiceDefault.class);

    private final List<DocumentLoader> loaders;
    private final DocumentTransformer chunker;
    private final List<ChunkEnricher> enrichers;
    private final VectorStore vectorStore;
    private final int batchSize;
    private final int maxRetries;

    public IngestionServiceDefault(List<DocumentLoader> loaders,
                            @Qualifier("chunker") DocumentTransformer chunker,
                            List<ChunkEnricher> enrichers,
                            VectorStore vectorStore,
                            @Value("${indexing.embed-batch-size:10}") int batchSize,
                            @Value("${indexing.embed-max-retries:6}") int maxRetries) {
        this.loaders = loaders;
        this.chunker = chunker;
        this.enrichers = enrichers;
        this.vectorStore = vectorStore;
        this.batchSize = Math.max(1, batchSize);
        this.maxRetries = Math.max(0, maxRetries);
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
        try {
            addInBatches(chunks, name);
        } catch (RuntimeException e) {
            // Pas de vecteurs partiels : sinon ils seraient retrouvés par le RAG alors que l'indexation a échoué.
            try {
                remove(name);
            } catch (RuntimeException ignored) {
                // l'erreur d'origine est plus utile que celle du nettoyage
            }
            throw e;
        }
        log.info("{} indexé : {} chunks", name, chunks.size());
        return new Result(name, chunks.size());
    }

    private void addInBatches(List<Document> chunks, String name) {
        int total = chunks.size();
        for (int from = 0; from < total; from += batchSize) {
            int to = Math.min(from + batchSize, total);
            addWithRetry(chunks.subList(from, to));
            log.info("{} : {}/{} chunks vectorisés", name, to, total);
        }
    }

    /** Réessaie avec une attente croissante (5 s, 10 s, 20 s... max 60 s) quand l'API répond quota dépassé ou surcharge. */
    private void addWithRetry(List<Document> batch) {
        long waitMs = 5_000;
        for (int attempt = 1; ; attempt++) {
            try {
                vectorStore.add(batch);
                return;
            } catch (RuntimeException e) {
                if (attempt > maxRetries || !AiErrors.isQuotaOrOverload(e)) {
                    throw e;
                }
                log.warn("Quota ou surcharge de l'API d'embeddings (essai {}/{}), nouvel essai dans {} s",
                        attempt, maxRetries, waitMs / 1000);
                pause(waitMs);
                waitMs = Math.min(waitMs * 2, 60_000);
            }
        }
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Indexation interrompue", ie);
        }
    }

    public void remove(String source) {
        vectorStore.delete(new FilterExpressionBuilder().eq("source", source).build());
    }
}
