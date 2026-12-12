package ma.zaari.med.rag.controllers;
import java.io.IOException; import java.util.*;
import org.springframework.core.io.ByteArrayResource; import org.springframework.core.io.Resource; import org.springframework.http.*; import org.springframework.security.core.Authentication; import org.springframework.util.StringUtils; import org.springframework.web.bind.annotation.*; import org.springframework.web.multipart.MultipartFile; import org.springframework.web.server.ResponseStatusException;
import ma.zaari.med.rag.entities.DocumentMetadata; import ma.zaari.med.rag.repositories.DocumentMetadataRepository; import ma.zaari.med.rag.services.*;
@RestController @RequestMapping("/api/ingest")
public class IngestionController {
 private final IngestionService ingestion; private final ReportStorageService storage; private final DocumentMetadataRepository documents;
 public IngestionController(IngestionService i,ReportStorageService s,DocumentMetadataRepository d){ingestion=i;storage=s;documents=d;}
 @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public List<IngestionService.Result> ingest(@RequestParam("files") List<MultipartFile> files,Authentication auth)throws IOException{
  List<IngestionService.Result> results=new ArrayList<>();
  for(MultipartFile file:files){String original=StringUtils.cleanPath(Objects.requireNonNullElse(file.getOriginalFilename(),"rapport.pdf"));if(!original.toLowerCase(Locale.ROOT).endsWith(".pdf"))throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Seuls les PDF sont acceptés");if(file.isEmpty())continue;
   String safe=original.replaceAll("[^\\p{L}\\p{N}._-]","_");if(documents.findByFilename(safe).isPresent())safe=UUID.randomUUID()+"-"+safe;final String storedName=safe;
   Resource resource=new ByteArrayResource(file.getBytes()){@Override public String getFilename(){return storedName;}};
   storage.store(storedName,file.getBytes());
   try{IngestionService.Result r=ingestion.ingest(resource);documents.save(new DocumentMetadata(storedName,original,file.getSize(),auth.getName()));results.add(new IngestionService.Result(original,r.chunks()));}
   catch(RuntimeException ex){ingestion.remove(storedName);storage.delete(storedName);throw ex;}
  } return results;
 }
 @DeleteMapping public void remove(@RequestParam("source") String source){DocumentMetadata d=documents.findByFilename(source).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Rapport introuvable"));ingestion.remove(source);storage.delete(source);documents.delete(d);}
}
