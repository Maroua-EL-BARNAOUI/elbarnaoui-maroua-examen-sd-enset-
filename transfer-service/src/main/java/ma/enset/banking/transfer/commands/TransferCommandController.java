package ma.enset.banking.transfer.commands;

import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/transfers/commands")
@PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
public class TransferCommandController {

    private final CommandGateway commandGateway;

    public TransferCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public ResponseEntity<CreatedTransfer> create(@Valid @RequestBody TransferRequest request) {
        UUID id = UUID.randomUUID();
        Instant date = request.date() == null ? Instant.now() : request.date();
        commandGateway.send(new CreateTransferCommand(id, request.beneficiaryId(),
                request.ribSource(), request.montant(), request.description(), date, request.type())).join();
        return ResponseEntity.created(URI.create("/api/transfers/queries/" + id)).body(new CreatedTransfer(id));
    }

    @PutMapping("/{id}/execute")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> execute(@PathVariable UUID id) {
        commandGateway.send(new ExecuteTransferCommand(id)).join();
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> reject(@PathVariable UUID id) {
        commandGateway.send(new RejectTransferCommand(id)).join();
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable UUID id) {
        commandGateway.send(new CancelTransferCommand(id)).join();
        return ResponseEntity.noContent().build();
    }

    public record CreatedTransfer(UUID id) {
    }
}
