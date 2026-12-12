package ma.zaari.med.rag.entities;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="chat_messages")
public class ChatMessage {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="conversation_id") private Conversation conversation;
 @Column(nullable=false) private String role;
 @Column(nullable=false,columnDefinition="TEXT") private String content;
 @Column(name="sources_json",columnDefinition="TEXT") private String sourcesJson="[]";
 private Instant createdAt=Instant.now(); protected ChatMessage(){}
 public ChatMessage(Conversation c,String role,String content,String sources){this.conversation=c;this.role=role;this.content=content;this.sourcesJson=sources==null?"[]":sources;}
 public Long getId(){return id;} public String getRole(){return role;} public String getContent(){return content;} public String getSourcesJson(){return sourcesJson;} public Instant getCreatedAt(){return createdAt;}
}
