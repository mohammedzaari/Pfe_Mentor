package ma.zaari.med.rag.controllers;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ma.zaari.med.rag.services.ChatService;

@RestController
@RequestMapping("api/chat")
public class ChatController {

    public record Question(String question) { }

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatService.Answer ask(@RequestBody Question body) {
        return chatService.ask(body.question());
    }
}
