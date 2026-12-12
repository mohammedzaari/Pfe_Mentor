package ma.zaari.med.rag.repositories;
import java.util.*; import org.springframework.data.jpa.repository.JpaRepository; import ma.zaari.med.rag.entities.Conversation;
public interface ConversationRepository extends JpaRepository<Conversation,UUID>{ List<Conversation> findByUserUsernameOrderByUpdatedAtDesc(String username); Optional<Conversation> findByIdAndUserUsername(UUID id,String username); }
