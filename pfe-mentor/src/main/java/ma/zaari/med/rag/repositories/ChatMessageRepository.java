package ma.zaari.med.rag.repositories;
import java.util.*; import org.springframework.data.jpa.repository.JpaRepository; import ma.zaari.med.rag.entities.ChatMessage;
public interface ChatMessageRepository extends JpaRepository<ChatMessage,Long>{ List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(UUID conversationId); }
