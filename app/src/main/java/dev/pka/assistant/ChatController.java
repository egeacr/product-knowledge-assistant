package dev.pka.assistant;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ShopAssistant shopAssistant;

    public ChatController(ShopAssistant shopAssistant) {
        this.shopAssistant = shopAssistant;
    }

    @PostMapping("/chat")
    public ChatResponse chat( @RequestHeader(name="X-Session-Id", defaultValue = "default") String sessionId,
            @Valid @RequestBody ChatRequest request) {
        var response = shopAssistant.chat(sessionId, request.message());
        return new ChatResponse(response);
    }
}
