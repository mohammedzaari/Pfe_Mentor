package ma.zaari.med.rag.retrieval;

import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Étape RETRIEVAL : la question est vectorisée (gemini-embedding) puis comparée aux chunks du VectorStore.
 * Point d'extension : une autre stratégie (hybride, re-ranking, filtre par filière...)
 * = un autre bean DocumentRetriever.
 */
@Configuration
public class RetrievalConfig {

    @Bean
    DocumentRetriever documentRetriever(VectorStore vectorStore,
                                        @Value("${retrieval.top-k:5}") int topK,
                                        @Value("${retrieval.min-score:0.5}") double minScore) {
        return VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .topK(topK)
                .similarityThreshold(minScore)
                .filterExpression(new FilterExpressionBuilder().eq("status", "ACTIVE").build())
                .build();
    }
}
