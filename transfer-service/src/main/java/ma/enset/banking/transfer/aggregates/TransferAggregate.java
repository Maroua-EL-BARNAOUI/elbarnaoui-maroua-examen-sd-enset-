package ma.enset.banking.transfer.aggregates;

import ma.enset.banking.transfer.commands.CancelTransferCommand;
import ma.enset.banking.transfer.commands.CreateTransferCommand;
import ma.enset.banking.transfer.commands.ExecuteTransferCommand;
import ma.enset.banking.transfer.commands.RejectTransferCommand;
import ma.enset.banking.transfer.events.TransferCanceledEvent;
import ma.enset.banking.transfer.events.TransferCreatedEvent;
import ma.enset.banking.transfer.events.TransferExecutedEvent;
import ma.enset.banking.transfer.events.TransferRejectedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

@Aggregate
public class TransferAggregate {

    @AggregateIdentifier
    private UUID id;
    private TransferStatus status;

    protected TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        AggregateLifecycle.apply(new TransferCreatedEvent(command.id(), command.beneficiaryId(),
                command.ribSource(), command.montant(), command.description(), command.date(),
                command.type(), TransferStatus.PENDING));
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        AggregateLifecycle.apply(new TransferExecutedEvent(id));
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        AggregateLifecycle.apply(new TransferRejectedEvent(id));
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        AggregateLifecycle.apply(new TransferCanceledEvent(id));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        id = event.id();
        status = event.etat();
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent event) {
        status = TransferStatus.EXECUTED;
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent event) {
        status = TransferStatus.REJECTED;
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent event) {
        status = TransferStatus.CANCELED;
    }
}
