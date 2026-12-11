package com.project.taskclient;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public String chat(@RequestParam String message)
    {
        return chatService.chat(message);
    }

    @PostMapping("/plan")
    public String plan(@RequestParam("hours") String hours){
        return chatService.planDay(hours);
    }
}
