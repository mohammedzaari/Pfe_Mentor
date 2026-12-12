package ma.zaari.med.rag.entities;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="documents")
public class DocumentMetadata {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false, unique=true) private String filename;
 @Column(nullable=false) private String originalName;
 private long sizeBytes;
 @Column(nullable=false) private String status="ACTIVE";
 private String uploadedBy;
 private Instant createdAt=Instant.now();
 private Instant archivedAt;
 protected DocumentMetadata() {}
 public DocumentMetadata(String filename,String originalName,long sizeBytes,String uploadedBy){this.filename=filename;this.originalName=originalName;this.sizeBytes=sizeBytes;this.uploadedBy=uploadedBy;}
 public Long getId(){return id;} public String getFilename(){return filename;} public String getOriginalName(){return originalName;} public long getSizeBytes(){return sizeBytes;} public String getStatus(){return status;} public String getUploadedBy(){return uploadedBy;} public Instant getCreatedAt(){return createdAt;} public Instant getArchivedAt(){return archivedAt;}
 public void archive(){status="ARCHIVED";archivedAt=Instant.now();} public void restore(){status="ACTIVE";archivedAt=null;}
}
