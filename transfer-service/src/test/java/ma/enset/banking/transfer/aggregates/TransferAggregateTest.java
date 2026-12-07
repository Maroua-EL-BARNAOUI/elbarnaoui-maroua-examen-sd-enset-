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
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Stream;

class TransferAggregateTest {

    private static final UUID ID = UUID.fromString("cd287652-6f93-46c8-8ad9-521c132bcef1");
    private static final UUID BENEFICIARY = UUID.fromString("c3987f0c-2720-454c-a9d4-7a812c2ebbd1");
    private static final String RIB = "999000000000000000000170";
    private static final Instant DATE = Instant.parse("2025-01-01T10:00:00Z");

    private AggregateTestFixture<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"100.0001", "19603"})
    void createsInPendingEvenAtExactBalance(String amount) {
        fixture.givenNoPriorActivity().when(command(amount))
                .expectSuccessfulHandlerExecution().expectEvents(created(amount));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "99.99", "100", "100.00"})
    void rejectsAmountsAtOrBelowThreshold(String amount) {
        fixture.givenNoPriorActivity().when(command(amount))
                .expectException(TransferRuleException.class)
                .expectExceptionMessage("Le montant doit être strictement supérieur à 100 DH.")
                .expectNoEvents();
    }

    @Test
    void rejectsInsufficientBalance() {
        fixture.givenNoPriorActivity().when(command("19603.01"))
                .expectException(TransferRuleException.class)
                .expectExceptionMessage("Le solde simulé du compte source est insuffisant.")
                .expectNoEvents();
    }

    @ParameterizedTest
    @MethodSource("allowedTransitions")
    void allowsEveryTransitionFromPending(Object command, Object event) {
        fixture.given(created("150.25")).when(command)
                .expectSuccessfulHandlerExecution().expectEvents(event);
    }

    @ParameterizedTest
    @MethodSource("forbiddenTransitions")
    void refusesEveryTransitionFromATerminalState(Object finalEvent, Object command) {
        fixture.given(created("150.25"), finalEvent).when(command)
                .expectException(TransferRuleException.class).expectNoEvents();
    }

    static Stream<Arguments> allowedTransitions() {
        return Stream.of(
                Arguments.of(new ExecuteTransferCommand(ID), new TransferExecutedEvent(ID)),
                Arguments.of(new RejectTransferCommand(ID), new TransferRejectedEvent(ID)),
                Arguments.of(new CancelTransferCommand(ID), new TransferCanceledEvent(ID)));
    }

    static Stream<Arguments> forbiddenTransitions() {
        return Stream.of(new TransferExecutedEvent(ID), new TransferRejectedEvent(ID), new TransferCanceledEvent(ID))
                .flatMap(event -> Stream.of(new ExecuteTransferCommand(ID), new RejectTransferCommand(ID),
                                new CancelTransferCommand(ID))
                        .map(command -> Arguments.of(event, command)));
    }

    private CreateTransferCommand command(String amount) {
        return new CreateTransferCommand(ID, BENEFICIARY, RIB, new BigDecimal(amount), "Test", DATE, TransferType.NORMAL);
    }

    private TransferCreatedEvent created(String amount) {
        return new TransferCreatedEvent(ID, BENEFICIARY, RIB, new BigDecimal(amount), "Test",
                DATE, TransferType.NORMAL, TransferStatus.PENDING);
    }
}
