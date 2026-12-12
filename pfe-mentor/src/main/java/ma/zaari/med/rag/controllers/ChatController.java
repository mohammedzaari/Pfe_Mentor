package ma.zaari.med.rag.controllers;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ma.zaari.med.rag.services.*;
@RestController @RequestMapping("/api/chat")
public class ChatController {
 public record Question(String message, UUID conversationId){}
 public record ChatResponse(UUID conversationId,String answer,List<String> sources){}
 private final ChatService chat; private final ConversationService conversations;
 public ChatController(ChatService c,ConversationService s){chat=c;conversations=s;}
 @PostMapping public ChatResponse ask(@RequestBody Question body,Authentication auth){
  if(body.message()==null||body.message().isBlank()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,"Question vide");
  var c=body.conversationId()==null?conversations.create(auth.getName()):null;
  var conversation=body.conversationId()==null?conversations.owned(c.id(),auth.getName()):conversations.owned(body.conversationId(),auth.getName());
  var previous=conversations.messages(conversation.getId(),auth.getName());
  var history=previous.stream().skip(Math.max(0,previous.size()-12)).map(m->m.role()+": "+m.content()).toList();
  conversations.saveMessage(conversation,"USER",body.message(),"[]");
  ChatService.Answer answer=chat.ask(body.message(),history);
  String sources=new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(answer.sources()).toString();
  conversations.saveMessage(conversation,"ASSISTANT",answer.answer(),sources);
  return new ChatResponse(conversation.getId(),answer.answer(),answer.sources());
 }
}
