package ma.enset.banking.transfer.events;

import ma.enset.banking.transfer.aggregates.TransferType;
import ma.enset.banking.transfer.commands.ExecuteTransferCommand;
import ma.enset.banking.transfer.exceptions.TransferRuleException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletionException;

@Component
@ProcessingGroup("instant-transfers")
public class InstantTransferExecutor {

    private final CommandGateway commandGateway;

    public InstantTransferExecutor(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        if (event.type() != TransferType.INSTANTANE) {
            return;
        }
        try {
            commandGateway.send(new ExecuteTransferCommand(event.id())).join();
        } catch (CompletionException exception) {
            boolean alreadyFinal = TransferRuleException.findDetails(exception)
                    .filter(details -> details.code() == TransferRuleException.Code.INVALID_TRANSITION)
                    .isPresent();
            if (!alreadyFinal) {
                throw exception;
            }
        }
    }
}
