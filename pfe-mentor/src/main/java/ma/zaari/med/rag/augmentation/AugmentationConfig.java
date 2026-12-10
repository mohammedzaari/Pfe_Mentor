package ma.zaari.med.rag.augmentation;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.generation.augmentation.QueryAugmenter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Étape AUGMENTATION : injecte les chunks retrouvés dans le prompt.
 * Si rien de pertinent n'est trouvé, le modèle reçoit une consigne de refus
 * au lieu d'inventer une réponse.
 */
@Configuration
public class AugmentationConfig {

    private static final String WITH_CONTEXT = """
            Contexte (extraits des documents) :
            ---------------------
            {context}
            ---------------------
            Réponds à la question en t'appuyant uniquement sur ce contexte.
            Si le contexte ne permet pas de répondre, dis-le clairement.

            Question : {query}
            Réponse :
            """;

    private static final String NO_CONTEXT = """
            Aucun document pertinent n'a été trouvé pour cette question.
            Réponds exactement : « Je n'ai pas trouvé cette information dans les documents indexés. »
            """;

    @Bean
    QueryAugmenter queryAugmenter() {
        return ContextualQueryAugmenter.builder()
                .promptTemplate(new PromptTemplate(WITH_CONTEXT))
                .emptyContextPromptTemplate(new PromptTemplate(NO_CONTEXT))
                .allowEmptyContext(false)
                .build();
    }
}
