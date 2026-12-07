package ma.enset.banking.chat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping
    public ChatReply ask(@Valid @RequestBody ChatRequest request, Principal principal) {
        UUID conversationId = request.conversationId() == null ? UUID.randomUUID() : request.conversationId();
        try {
            String reply = prompt(request.message(), conversationId, principal).call().content();
            if (reply == null || reply.isBlank()) {
                reply = "Les données disponibles ne permettent pas de répondre à cette question.";
            }
            return new ChatReply(conversationId, reply);
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Le modèle ou les outils bancaires sont indisponibles.", exception);
        }
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@Valid @RequestBody ChatRequest request, Principal principal) {
        if (request.conversationId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un identifiant de conversation est requis pour le streaming.");
        }
        return prompt(request.message(), request.conversationId(), principal).stream().content();
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail handleStatus(ResponseStatusException exception) {
        return exception.getBody();
    }

    private ChatClient.ChatClientRequestSpec prompt(String message, UUID conversationId, Principal principal) {
        String user = principal == null ? "demo" : principal.getName();
        return chatClient.prompt().user(message)
                .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, user + ":" + conversationId));
    }

    public record ChatRequest(
            @NotBlank(message = "Le message est obligatoire.") @Size(max = 2000) String message,
            UUID conversationId) {
    }

    public record ChatReply(UUID conversationId, String reply) {
    }
}
