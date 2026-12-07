package ma.enset.banking.beneficiary.query;

import ma.enset.banking.beneficiary.aggregates.PersonType;
import ma.enset.banking.beneficiary.events.BeneficiaryCreatedEvent;
import ma.enset.banking.beneficiary.events.BeneficiaryDeletedEvent;
import ma.enset.banking.beneficiary.events.BeneficiaryUpdatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.cloud.config.enabled=false")
@Import(BeneficiaryProjector.class)
class BeneficiaryProjectionTest {

    @Autowired
    private BeneficiaryProjector projector;

    @Autowired
    private BeneficiaryRepository repository;

    @Test
    void persistsCreationUpdateAndDeletionInH2() {
        UUID id = UUID.randomUUID();
        String rib = "999000000000000000000170";
        projector.on(new BeneficiaryCreatedEvent(id, "Amrani", "Lina", rib, PersonType.PHYSIQUE));
        repository.flush();

        assertThat(repository.findById(id).map(BeneficiaryProjection::toView)).contains(
                new BeneficiaryView(id, "Amrani", "Lina", rib, PersonType.PHYSIQUE));

        projector.on(new BeneficiaryUpdatedEvent(id, "Amrani", "Lina Mariam", rib, PersonType.PHYSIQUE));
        repository.flush();

        assertThat(repository.findById(id).map(BeneficiaryProjection::toView)).contains(
                new BeneficiaryView(id, "Amrani", "Lina Mariam", rib, PersonType.PHYSIQUE));

        projector.on(new BeneficiaryDeletedEvent(id));
        repository.flush();
        assertThat(repository.findById(id)).isEmpty();
    }
}
