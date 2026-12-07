package ma.enset.banking.transfer.query;

import ma.enset.banking.transfer.aggregates.TransferStatus;
import ma.enset.banking.transfer.events.TransferCanceledEvent;
import ma.enset.banking.transfer.events.TransferCreatedEvent;
import ma.enset.banking.transfer.events.TransferExecutedEvent;
import ma.enset.banking.transfer.events.TransferRejectedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TransferProjector {

    private final TransferRepository repository;

    public TransferProjector(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        repository.save(new TransferProjection(event));
    }

    @EventHandler
    public void on(TransferExecutedEvent event) {
        updateStatus(event.id(), TransferStatus.EXECUTED);
    }

    @EventHandler
    public void on(TransferRejectedEvent event) {
        updateStatus(event.id(), TransferStatus.REJECTED);
    }

    @EventHandler
    public void on(TransferCanceledEvent event) {
        updateStatus(event.id(), TransferStatus.CANCELED);
    }

    private void updateStatus(UUID id, TransferStatus status) {
        TransferProjection projection = repository.findById(id).orElseThrow();
        projection.changeStatus(status);
        repository.save(projection);
    }
}
