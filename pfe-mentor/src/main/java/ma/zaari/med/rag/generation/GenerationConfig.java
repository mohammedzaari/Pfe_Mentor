package ma.zaari.med.rag.generation;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.QueryAugmenter;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Étape GENERATION : assemble le pipeline (retrieval + augmentation) dans un ChatClient
 * adossé au modèle de chat Gemini (CHAT_MODEL). Dépend uniquement d'abstractions.
 */
@Configuration
public class GenerationConfig {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder,
                          DocumentRetriever retriever,
                          QueryAugmenter augmenter) {
        return builder
                .defaultSystem("Tu es un mentor qui aide les étudiants dans leur PFE. Réponds en français, de façon claire et concise.")
                .defaultAdvisors(RetrievalAugmentationAdvisor.builder()
                        .documentRetriever(retriever)
                        .queryAugmenter(augmenter)
                        .build())
                .build();
    }
}
