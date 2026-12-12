package ma.zaari.med.rag.indexing;


import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.IntStream;

import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class IndexationConfig {

    /**
     * Point d'extension n°3 : le découpage est un DocumentTransformer de Spring AI.
     * Une autre stratégie = un autre bean nommé "chunker".
     */
    @Bean
    DocumentTransformer chunker(@Value("${indexing.chunk-size:500}") int chunkSize) {
        return TokenTextSplitter.builder().withChunkSize(chunkSize).build();
    }

    @Bean
    @Order(0)
    ChunkEnricher sourceEnricher() {
        return (chunks, source) -> chunks.stream()
                .map(c -> c.mutate()
                        .metadata("source", source)
                        .metadata("status", "ACTIVE")
                        .metadata("ingested_at", Instant.now().toString())
                        .build())
                .toList();
    }

    /** Position du chunk et identifiant stable : ré-indexer un fichier ne crée pas de doublons. */
    @Bean
    @Order(100)
    ChunkEnricher positionAndIdEnricher() {
        return (chunks, source) -> IntStream.range(0, chunks.size())
                .mapToObj(i -> {
                    Document c = chunks.get(i);
                    String key = source + "|" + i + "|" + Objects.toString(c.getText(), "");
                    String id = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)).toString();
                    return c.mutate().id(id).metadata("chunk_index", i).build();
                })
                .toList();
    }
}
