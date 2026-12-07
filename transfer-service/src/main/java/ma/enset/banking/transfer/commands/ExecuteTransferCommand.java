package ma.enset.banking.transfer.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record ExecuteTransferCommand(@TargetAggregateIdentifier UUID id) {
}
