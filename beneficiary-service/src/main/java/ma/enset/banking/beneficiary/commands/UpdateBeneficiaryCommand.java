package ma.enset.banking.beneficiary.commands;

import ma.enset.banking.beneficiary.aggregates.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record UpdateBeneficiaryCommand(@TargetAggregateIdentifier UUID id, String nom, String prenom, String rib, PersonType typePersonne) {
}
