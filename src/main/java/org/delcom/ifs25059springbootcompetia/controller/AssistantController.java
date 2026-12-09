package org.delcom.ifs25059springbootcompetia.controller;

import org.delcom.ifs25059springbootcompetia.usecase.ChatAssistantUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {
    private final ChatAssistantUseCase assistant;
    public AssistantController(ChatAssistantUseCase assistant) { this.assistant = assistant; }

    @PostMapping("/chat")
    public Map<String, String> chat(@Valid @RequestBody ChatRequest request) {
        return assistant.execute(request.message());
    }
    public record ChatRequest(@NotBlank @Size(max = 1200) String message) { }
}
