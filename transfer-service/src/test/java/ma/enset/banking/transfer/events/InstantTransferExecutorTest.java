package ma.enset.banking.transfer.events;

import ma.enset.banking.transfer.aggregates.TransferStatus;
import ma.enset.banking.transfer.aggregates.TransferType;
import ma.enset.banking.transfer.commands.ExecuteTransferCommand;
import ma.enset.banking.transfer.exceptions.TransferRuleException;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class InstantTransferExecutorTest {

    private final CommandGateway gateway = mock(CommandGateway.class);
    private final InstantTransferExecutor executor = new InstantTransferExecutor(gateway);

    @Test
    void executesInstantTransfer() {
        var event = created(TransferType.INSTANTANE);
        when(gateway.send(any(ExecuteTransferCommand.class))).thenReturn(CompletableFuture.completedFuture(null));

        executor.on(event);
        verify(gateway).send(new ExecuteTransferCommand(event.id()));
    }

    @Test
    void leavesNormalTransferPending() {
        executor.on(created(TransferType.NORMAL));
        verifyNoInteractions(gateway);
    }

    @Test
    void replayDoesNotRetryAnAlreadyTerminalTransfer() {
        when(gateway.send(any(ExecuteTransferCommand.class)))
                .thenReturn(CompletableFuture.failedFuture(new TransferRuleException(
                        TransferRuleException.Code.INVALID_TRANSITION, "Transition interdite.")));

        assertThatCode(() -> executor.on(created(TransferType.INSTANTANE))).doesNotThrowAnyException();
    }

    private TransferCreatedEvent created(TransferType type) {
        return new TransferCreatedEvent(UUID.randomUUID(), UUID.randomUUID(), "999000000000000000000170",
                BigDecimal.valueOf(150), null, Instant.now(), type, TransferStatus.PENDING);
    }
}
