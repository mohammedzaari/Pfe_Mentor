package ma.zaari.med.rag.services;

import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ma.zaari.med.rag.entities.*;
import ma.zaari.med.rag.repositories.*;

@Service
public class ConversationService {
 public record ConversationView(UUID id,String title,java.time.Instant createdAt,java.time.Instant updatedAt){}
 public record MessageView(Long id,String role,String content,String sourcesJson,java.time.Instant createdAt){}
 private final ConversationRepository conversations; private final ChatMessageRepository messages; private final UserRepository users;
 public ConversationService(ConversationRepository c,ChatMessageRepository m,UserRepository u){this.conversations=c;this.messages=m;this.users=u;}
 public List<ConversationView> list(String username){return conversations.findByUserUsernameOrderByUpdatedAtDesc(username).stream().map(c->view(c)).toList();}
 @Transactional public ConversationView create(String username){AppUser u=users.findByUsername(username).orElseThrow();return view(conversations.save(new Conversation(u,"Nouvelle conversation")));}
 public List<MessageView> messages(UUID id,String username){Conversation c=owned(id,username);return messages.findByConversationIdOrderByCreatedAtAsc(c.getId()).stream().map(m->new MessageView(m.getId(),m.getRole(),m.getContent(),m.getSourcesJson(),m.getCreatedAt())).toList();}
 @Transactional public Conversation owned(UUID id,String username){return conversations.findByIdAndUserUsername(id,username).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Conversation introuvable"));}
 @Transactional public ConversationView rename(UUID id,String username,String title){Conversation c=owned(id,username);if(title==null||title.isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Titre obligatoire");c.rename(title.trim());return view(c);}
 @Transactional public void delete(UUID id,String username){owned(id,username);conversations.deleteById(id);}
 @Transactional public void saveMessage(Conversation c,String role,String content,String sources){Conversation managed=conversations.findById(c.getId()).orElseThrow();messages.save(new ChatMessage(managed,role,content,sources));if("USER".equals(role))managed.titleFromFirstMessage(content);else managed.touch();}
 private ConversationView view(Conversation c){return new ConversationView(c.getId(),c.getTitle(),c.getCreatedAt(),c.getUpdatedAt());}
}
