package ma.enset.banking.beneficiary.aggregates;

import ma.enset.banking.beneficiary.commands.CreateBeneficiaryCommand;
import ma.enset.banking.beneficiary.commands.DeleteBeneficiaryCommand;
import ma.enset.banking.beneficiary.commands.UpdateBeneficiaryCommand;
import ma.enset.banking.beneficiary.events.BeneficiaryCreatedEvent;
import ma.enset.banking.beneficiary.events.BeneficiaryDeletedEvent;
import ma.enset.banking.beneficiary.events.BeneficiaryUpdatedEvent;
import ma.enset.banking.beneficiary.exceptions.InvalidBeneficiaryException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class BeneficiaryAggregateTest {

    private static final UUID ID = UUID.fromString("23c79d86-45bb-420d-80a0-ece3c5cb2c17");
    private static final String VALID_RIB = "999000000000000000000170";
    private static final PersonType TYPE = PersonType.PHYSIQUE;

    private AggregateTestFixture<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
    }

    @Test
    void createsWithValidRib() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Amrani", "Lina", VALID_RIB, TYPE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(created());
    }

    @Test
    void rejectsInvalidRibKey() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Amrani", "Lina", "999000000000000000000100", TYPE))
                .expectException(InvalidBeneficiaryException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsBlankName() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, " ", "Lina", VALID_RIB, TYPE))
                .expectException(InvalidBeneficiaryException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsMissingType() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaryCommand(ID, "Amrani", "Lina", VALID_RIB, null))
                .expectException(InvalidBeneficiaryException.class)
                .expectNoEvents();
    }

    @Test
    void updatesExistingBeneficiary() {
        fixture.given(created())
                .when(new UpdateBeneficiaryCommand(ID, "Amrani", "Lina Mariam", VALID_RIB, TYPE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryUpdatedEvent(ID, "Amrani", "Lina Mariam", VALID_RIB, TYPE));
    }

    @Test
    void deletesExistingBeneficiary() {
        fixture.given(created())
                .when(new DeleteBeneficiaryCommand(ID))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaryDeletedEvent(ID));
    }

    private BeneficiaryCreatedEvent created() {
        return new BeneficiaryCreatedEvent(ID, "Amrani", "Lina", VALID_RIB, TYPE);
    }
}
