package ma.enset.banking.beneficiary.query;

import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class BeneficiaryQueryHandlers {

    private final BeneficiaryRepository repository;
    private final EventStore eventStore;

    public BeneficiaryQueryHandlers(BeneficiaryRepository repository, EventStore eventStore) {
        this.repository = repository;
        this.eventStore = eventStore;
    }

    @QueryHandler
    public List<BeneficiaryView> handle(BeneficiaryQueries.FindAll query) {
        return repository.findAll(Sort.by("nom", "prenom", "id")).stream()
                .map(BeneficiaryProjection::toView)
                .toList();
    }

    @QueryHandler
    public Optional<BeneficiaryView> handle(BeneficiaryQueries.FindById query) {
        return repository.findById(query.id()).map(BeneficiaryProjection::toView);
    }

    @QueryHandler
    public List<BeneficiaryEventView> handle(BeneficiaryQueries.FindEvents query) {
        return eventStore.readEvents(query.id().toString()).asStream()
                .map(event -> new BeneficiaryEventView(event.getSequenceNumber(), event.getTimestamp(),
                        event.getPayloadType().getSimpleName(), event.getPayload()))
                .toList();
    }
}
