package ma.enset.banking.beneficiary.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record DeleteBeneficiaryCommand(@TargetAggregateIdentifier UUID id) {
}
