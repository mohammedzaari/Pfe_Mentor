package ma.zaari.med.rag.controllers;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ma.zaari.med.rag.services.ConversationService;
@RestController @RequestMapping("/api/conversations")
public class ConversationController {
 public record RenameBody(String title){}
 private final ConversationService service;
 public ConversationController(ConversationService s){service=s;}
 @GetMapping public List<ConversationService.ConversationView> list(Authentication a){return service.list(a.getName());}
 @PostMapping public ConversationService.ConversationView create(Authentication a){return service.create(a.getName());}
 @GetMapping("/{id}/messages") public List<ConversationService.MessageView> messages(@PathVariable UUID id,Authentication a){return service.messages(id,a.getName());}
 @PatchMapping("/{id}") public ConversationService.ConversationView rename(@PathVariable UUID id,@RequestBody RenameBody b,Authentication a){return service.rename(id,a.getName(),b.title());}
 @DeleteMapping("/{id}") public void delete(@PathVariable UUID id,Authentication a){service.delete(id,a.getName());}
}
