package ma.enset.banking.transfer.query;

import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transfers/queries")
@PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public List<TransferView> all() {
        return queryGateway.query(new TransferQueries.FindAll(),
                ResponseTypes.multipleInstancesOf(TransferView.class)).join();
    }

    @GetMapping("/{id}")
    public TransferView find(@PathVariable UUID id) {
        return queryGateway.query(new TransferQueries.FindById(id),
                ResponseTypes.optionalInstanceOf(TransferView.class)).join()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Virement introuvable."));
    }

    @GetMapping("/by-beneficiary/{id}")
    public List<TransferView> byBeneficiary(@PathVariable UUID id) {
        return queryGateway.query(new TransferQueries.FindByBeneficiary(id),
                ResponseTypes.multipleInstancesOf(TransferView.class)).join();
    }

    @GetMapping("/{id}/events")
    public List<TransferEventView> events(@PathVariable UUID id) {
        List<TransferEventView> events = queryGateway.query(new TransferQueries.FindEvents(id),
                ResponseTypes.multipleInstancesOf(TransferEventView.class)).join();
        if (events.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Historique du virement introuvable.");
        }
        return events;
    }
}
