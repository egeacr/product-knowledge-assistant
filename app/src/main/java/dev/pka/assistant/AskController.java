package dev.pka.assistant;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AskController {

    private final AskService askService;

    public AskController(AskService askService) {
        this.askService = askService;
    }

    @PostMapping("/ask")
    public ChatResponse ask(@Valid @RequestBody ChatRequest request) {
        var response = askService.ask(request.message());
        return new ChatResponse(response);
    }

    @PostMapping("/recommend")
    public List<Recommendation> recommend(@Valid @RequestBody ChatRequest request) {
        return askService.recommend(request.message());
    }
}
