package ma.enset.banking.beneficiary.commands;

import jakarta.validation.Valid;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/beneficiaries/commands")
@PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;

    public BeneficiaryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/create")
    public ResponseEntity<CreatedBeneficiary> create(@Valid @RequestBody BeneficiaryRequest request) {
        UUID id = UUID.randomUUID();
        commandGateway.send(new CreateBeneficiaryCommand(
                id, request.nom(), request.prenom(), request.rib(), request.typePersonne())).join();
        return ResponseEntity.created(URI.create("/api/beneficiaries/queries/" + id))
                .body(new CreatedBeneficiary(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody BeneficiaryRequest request) {
        commandGateway.send(new UpdateBeneficiaryCommand(
                id, request.nom(), request.prenom(), request.rib(), request.typePersonne())).join();
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        commandGateway.send(new DeleteBeneficiaryCommand(id)).join();
        return ResponseEntity.noContent().build();
    }

    public record CreatedBeneficiary(UUID id) {
    }
}
