package ma.enset.banking.beneficiary.aggregates;

import ma.enset.banking.beneficiary.commands.CreateBeneficiaryCommand;
import ma.enset.banking.beneficiary.commands.DeleteBeneficiaryCommand;
import ma.enset.banking.beneficiary.commands.UpdateBeneficiaryCommand;
import ma.enset.banking.beneficiary.events.BeneficiaryCreatedEvent;
import ma.enset.banking.beneficiary.events.BeneficiaryDeletedEvent;
import ma.enset.banking.beneficiary.events.BeneficiaryUpdatedEvent;
import ma.enset.banking.beneficiary.exceptions.InvalidBeneficiaryException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private UUID id;

    protected BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        validateIdentity(command.nom(), command.prenom(), command.typePersonne());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.id(), command.nom().strip(), command.prenom().strip(), command.rib(), command.typePersonne()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        validateIdentity(command.nom(), command.prenom(), command.typePersonne());
        AggregateLifecycle.apply(new BeneficiaryUpdatedEvent(
                id, command.nom().strip(), command.prenom().strip(), command.rib(), command.typePersonne()));
    }

    @CommandHandler
    public void handle(DeleteBeneficiaryCommand command) {
        AggregateLifecycle.apply(new BeneficiaryDeletedEvent(id));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        id = event.id();
    }

    @EventSourcingHandler
    public void on(BeneficiaryDeletedEvent event) {
        AggregateLifecycle.markDeleted();
    }

    private static void validateIdentity(String nom, String prenom, PersonType typePersonne) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new InvalidBeneficiaryException("Le nom et le prénom sont obligatoires.");
        }
        if (typePersonne == null) {
            throw new InvalidBeneficiaryException("Le type de personne est obligatoire.");
        }
    }
}
