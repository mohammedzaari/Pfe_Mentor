package ma.zaari.med.rag.services;

import java.util.List;
import java.util.Objects;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.stereotype.Service;

/** Pose la question au pipeline RAG et renvoie la réponse avec ses sources (citations). */
@Service
public class ChatServiceDefault implements ChatService {

    private final ChatClient chatClient;

    public ChatServiceDefault(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override public Answer ask(String question) { return ask(question, List.of()); }

    @Override
    @SuppressWarnings("unchecked")
    public Answer ask(String question, List<String> history) {
        String conversationContext = history == null || history.isEmpty() ? "" :
                "Historique récent de la conversation (à utiliser seulement pour comprendre les références) :\n" + String.join("\n", history) + "\n\n";
        String systemPrompt = "Tu es un mentor qui aide les étudiants dans leur PFE. Réponds en français, de façon claire et concise.\n" + conversationContext;
        ChatClientResponse response = chatClient.prompt().system(systemPrompt).user(question).call().chatClientResponse();

        List<Document> used = (List<Document>) response.context()
                .getOrDefault(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT, List.of());
        List<String> sources = used.stream()
                .map(d -> d.getMetadata().get("source") + " (p. " + d.getMetadata().get("page_number") + ")")
                .distinct()
                .toList();

        return new Answer(response.chatResponse().getResult().getOutput().getText(), sources);
    }
}
