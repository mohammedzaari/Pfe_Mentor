package ma.zaari.med.rag.entities;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Entity @Table(name="conversations")
public class Conversation {
 @Id private UUID id=UUID.randomUUID();
 @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="user_id") private AppUser user;
 @Column(nullable=false) private String title;
 private Instant createdAt=Instant.now(); private Instant updatedAt=Instant.now();
 protected Conversation(){} public Conversation(AppUser user,String title){this.user=user;this.title=title;}
 public UUID getId(){return id;} public AppUser getUser(){return user;} public String getTitle(){return title;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
 public void rename(String t){title=t;touch();} public void titleFromFirstMessage(String message){if("Nouvelle conversation".equals(title)&&message!=null&&!message.isBlank()){String t=message.trim().replaceAll("\\s+"," ");title=t.length()>60?t.substring(0,57)+"...":t;touch();}} public void touch(){updatedAt=Instant.now();}
}
