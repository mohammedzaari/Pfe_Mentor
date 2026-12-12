package ma.zaari.med.rag.controllers;
import java.nio.charset.StandardCharsets; import java.util.*;
import org.springframework.core.io.Resource; import org.springframework.http.*; import org.springframework.web.bind.annotation.*;
import ma.zaari.med.rag.entities.DocumentMetadata; import ma.zaari.med.rag.repositories.DocumentMetadataRepository; import ma.zaari.med.rag.services.*;
@RestController @RequestMapping("/api/reports")
public class ReportController {
 public record ReportView(String filename,String originalName,long sizeBytes,String status,String uploadedBy,java.time.Instant createdAt,java.time.Instant archivedAt){}
 private final ReportStorageService storage; private final DocumentMetadataRepository documents; private final IngestionService ingestion;
 public ReportController(ReportStorageService s,DocumentMetadataRepository d,IngestionService i){storage=s;documents=d;ingestion=i;}
 @GetMapping public List<ReportView> list(@RequestParam(required=false) String status){String st=status==null?"ACTIVE":status.toUpperCase();if(!st.equals("ACTIVE")&&!st.equals("ARCHIVED"))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Statut invalide");return documents.findByStatusOrderByCreatedAtDesc(st).stream().map(this::view).toList();}
 @GetMapping("/{name:.+}/download") public ResponseEntity<Resource> download(@PathVariable String name){DocumentMetadata d=documents.findByFilename(name).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));Resource f=storage.load(name);return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(d.getOriginalName(),StandardCharsets.UTF_8).build().toString()).body(f);}
 @PostMapping("/{name:.+}/archive") @ResponseStatus(HttpStatus.NO_CONTENT) public void archive(@PathVariable String name){DocumentMetadata d=documents.findByFilename(name).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));if(d.getStatus().equals("ARCHIVED"))return;ingestion.remove(name);d.archive();documents.save(d);}
 @PostMapping("/{name:.+}/restore") @ResponseStatus(HttpStatus.NO_CONTENT) public void restore(@PathVariable String name){DocumentMetadata d=documents.findByFilename(name).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));if(d.getStatus().equals("ACTIVE"))return;var file=storage.load(name);var result=ingestion.ingest(file);d.restore();documents.save(d);}
 @DeleteMapping("/{name:.+}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable String name){DocumentMetadata d=documents.findByFilename(name).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));ingestion.remove(name);storage.delete(name);documents.delete(d);}
 private ReportView view(DocumentMetadata d){return new ReportView(d.getFilename(),d.getOriginalName(),d.getSizeBytes(),d.getStatus(),d.getUploadedBy(),d.getCreatedAt(),d.getArchivedAt());}
}
