package ma.enset.banking.transfer.query;

import ma.enset.banking.transfer.aggregates.TransferStatus;
import ma.enset.banking.transfer.aggregates.TransferType;
import ma.enset.banking.transfer.events.TransferCreatedEvent;
import ma.enset.banking.transfer.events.TransferExecutedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.cloud.config.enabled=false")
@Import(TransferProjector.class)
class TransferProjectionTest {

    @Autowired
    private TransferRepository repository;

    @Autowired
    private TransferProjector projector;

    @Test
    void preservesAmountAndProjectsStateInH2() {
        UUID id = UUID.randomUUID();
        UUID beneficiary = UUID.randomUUID();
        BigDecimal amount = new BigDecimal("150.0123456789");
        projector.on(new TransferCreatedEvent(id, beneficiary, "999000000000000000000170", amount, null,
                Instant.now(), TransferType.NORMAL, TransferStatus.PENDING));
        repository.flush();

        projector.on(new TransferExecutedEvent(id));
        repository.flush();

        assertThat(repository.findByBeneficiaryIdOrderByDateDescIdAsc(beneficiary))
                .singleElement()
                .satisfies(projection -> {
                    assertThat(projection.toView().montant()).isEqualTo(amount);
                    assertThat(projection.toView().etat()).isEqualTo(TransferStatus.EXECUTED);
                });
    }
}
