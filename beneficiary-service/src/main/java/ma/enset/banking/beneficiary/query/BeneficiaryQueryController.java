package ma.enset.banking.beneficiary.query;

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
@RequestMapping("/api/beneficiaries/queries")
@PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public List<BeneficiaryView> all() {
        return queryGateway.query(new BeneficiaryQueries.FindAll(),
                ResponseTypes.multipleInstancesOf(BeneficiaryView.class)).join();
    }

    @GetMapping("/{id}")
    public BeneficiaryView find(@PathVariable UUID id) {
        return queryGateway.query(new BeneficiaryQueries.FindById(id),
                ResponseTypes.optionalInstanceOf(BeneficiaryView.class)).join()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bénéficiaire introuvable."));
    }

    @GetMapping("/{id}/events")
    public List<BeneficiaryEventView> events(@PathVariable UUID id) {
        List<BeneficiaryEventView> events = queryGateway.query(new BeneficiaryQueries.FindEvents(id),
                ResponseTypes.multipleInstancesOf(BeneficiaryEventView.class)).join();
        if (events.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Historique du bénéficiaire introuvable.");
        }
        return events;
    }
}
