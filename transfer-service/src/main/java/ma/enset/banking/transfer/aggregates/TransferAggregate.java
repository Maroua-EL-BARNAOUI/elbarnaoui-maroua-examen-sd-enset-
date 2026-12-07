package ma.enset.banking.transfer.aggregates;

import ma.enset.banking.transfer.commands.CancelTransferCommand;
import ma.enset.banking.transfer.commands.CreateTransferCommand;
import ma.enset.banking.transfer.commands.ExecuteTransferCommand;
import ma.enset.banking.transfer.commands.RejectTransferCommand;
import ma.enset.banking.transfer.events.TransferCanceledEvent;
import ma.enset.banking.transfer.events.TransferCreatedEvent;
import ma.enset.banking.transfer.events.TransferExecutedEvent;
import ma.enset.banking.transfer.events.TransferRejectedEvent;
import ma.enset.banking.transfer.exceptions.TransferRuleException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Aggregate
public class TransferAggregate {

    private static final BigDecimal MINIMUM_AMOUNT = BigDecimal.valueOf(100);
    private static final Map<TransferStatus, Set<TransferStatus>> ALLOWED_TRANSITIONS = Map.of(
            TransferStatus.PENDING, Set.of(TransferStatus.EXECUTED, TransferStatus.REJECTED, TransferStatus.CANCELED),
            TransferStatus.EXECUTED, Set.of(),
            TransferStatus.REJECTED, Set.of(),
            TransferStatus.CANCELED, Set.of());

    @AggregateIdentifier
    private UUID id;
    private TransferStatus status;

    protected TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        validateCreation(command);
        AggregateLifecycle.apply(new TransferCreatedEvent(command.id(), command.beneficiaryId(),
                command.ribSource(), command.montant(), command.description(), command.date(),
                command.type(), TransferStatus.PENDING));
    }

    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        requireTransition(TransferStatus.EXECUTED);
        AggregateLifecycle.apply(new TransferExecutedEvent(id));
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        requireTransition(TransferStatus.REJECTED);
        AggregateLifecycle.apply(new TransferRejectedEvent(id));
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        requireTransition(TransferStatus.CANCELED);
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

    private void requireTransition(TransferStatus target) {
        if (!ALLOWED_TRANSITIONS.get(status).contains(target)) {
            throw new TransferRuleException(TransferRuleException.Code.INVALID_TRANSITION,
                    "Transition interdite de " + status + " vers " + target + ".");
        }
    }

    private static void validateCreation(CreateTransferCommand command) {
        if (command.montant() == null || command.montant().compareTo(MINIMUM_AMOUNT) <= 0) {
            throw new TransferRuleException(TransferRuleException.Code.INVALID_TRANSFER,
                    "Le montant doit être strictement supérieur à 100 DH.");
        }
        if (command.beneficiaryId() == null || command.type() == null || command.date() == null) {
            throw new TransferRuleException(TransferRuleException.Code.INVALID_TRANSFER,
                    "Le bénéficiaire, le type et la date sont obligatoires.");
        }
        if (command.ribSource() == null || !command.ribSource().matches("[0-9]{24}")) {
            throw new TransferRuleException(TransferRuleException.Code.INVALID_TRANSFER,
                    "Le RIB source doit contenir 24 chiffres.");
        }
        if (!hasSufficientBalance(command.ribSource(), command.montant())) {
            throw new TransferRuleException(TransferRuleException.Code.INSUFFICIENT_FUNDS,
                    "Le solde simulé du compte source est insuffisant.");
        }
    }

    private static boolean hasSufficientBalance(String ribSource, BigDecimal montant) {
        // Simulation bancaire déterministe donnant un solde compris entre 1 000 et 21 000 DH.
        BigDecimal available = BigDecimal.valueOf(1_000L + Math.floorMod(ribSource.hashCode(), 20_001));
        return available.compareTo(montant) >= 0;
    }
}
