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

import java.math.BigInteger;
import java.util.UUID;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private UUID id;

    protected BeneficiaryAggregate() {
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        validateDetails(command.nom(), command.prenom(), command.rib(), command.typePersonne());
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.id(), command.nom().strip(), command.prenom().strip(), command.rib(), command.typePersonne()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaryCommand command) {
        validateDetails(command.nom(), command.prenom(), command.rib(), command.typePersonne());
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

    private static void validateDetails(String nom, String prenom, String rib, PersonType typePersonne) {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new InvalidBeneficiaryException("Le nom et le prénom sont obligatoires.");
        }
        if (typePersonne == null) {
            throw new InvalidBeneficiaryException("Le type de personne est obligatoire.");
        }
        if (!isRibValid(rib)) {
            throw new InvalidBeneficiaryException("Le RIB marocain doit contenir 24 chiffres et une clé modulo 97 valide.");
        }
    }

    private static boolean isRibValid(String rib) {
        // Simulation locale de la réponse du service bancaire de validation.
        if (rib == null || !rib.matches("[0-9]{24}")) {
            return false;
        }
        BigInteger body = new BigInteger(rib.substring(0, 22));
        int remainder = body.multiply(BigInteger.valueOf(100)).mod(BigInteger.valueOf(97)).intValueExact();
        int providedKey = Integer.parseInt(rib.substring(22));
        return providedKey == 97 - remainder;
    }
}
