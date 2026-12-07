package ma.enset.banking.transfer.query;

import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TransferQueryHandlers {

    private final TransferRepository repository;
    private final EventStore eventStore;

    public TransferQueryHandlers(TransferRepository repository, EventStore eventStore) {
        this.repository = repository;
        this.eventStore = eventStore;
    }

    @QueryHandler
    public List<TransferView> handle(TransferQueries.FindAll query) {
        return repository.findAll(Sort.by(Sort.Order.desc("date"), Sort.Order.asc("id"))).stream()
                .map(TransferProjection::toView)
                .toList();
    }

    @QueryHandler
    public Optional<TransferView> handle(TransferQueries.FindById query) {
        return repository.findById(query.id()).map(TransferProjection::toView);
    }

    @QueryHandler
    public List<TransferView> handle(TransferQueries.FindByBeneficiary query) {
        return repository.findByBeneficiaryIdOrderByDateDescIdAsc(query.id()).stream()
                .map(TransferProjection::toView)
                .toList();
    }

    @QueryHandler
    public List<TransferView> handle(TransferQueries.FindByStatus query) {
        return repository.findByEtatOrderByDateDescIdAsc(query.etat()).stream()
                .map(TransferProjection::toView)
                .toList();
    }

    @QueryHandler
    public List<TransferEventView> handle(TransferQueries.FindEvents query) {
        return eventStore.readEvents(query.id().toString()).asStream()
                .map(event -> new TransferEventView(event.getSequenceNumber(), event.getTimestamp(),
                        event.getPayloadType().getSimpleName(), event.getPayload()))
                .toList();
    }
}
