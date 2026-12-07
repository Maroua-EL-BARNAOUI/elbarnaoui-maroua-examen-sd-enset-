package ma.enset.banking.beneficiary.query;

import ma.enset.banking.beneficiary.events.BeneficiaryCreatedEvent;
import ma.enset.banking.beneficiary.events.BeneficiaryDeletedEvent;
import ma.enset.banking.beneficiary.events.BeneficiaryUpdatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryProjector {

    private final BeneficiaryRepository repository;

    public BeneficiaryProjector(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new BeneficiaryProjection(
                event.id(), event.nom(), event.prenom(), event.rib(), event.typePersonne()));
    }

    @EventHandler
    public void on(BeneficiaryUpdatedEvent event) {
        repository.save(new BeneficiaryProjection(
                event.id(), event.nom(), event.prenom(), event.rib(), event.typePersonne()));
    }

    @EventHandler
    public void on(BeneficiaryDeletedEvent event) {
        repository.deleteById(event.id());
    }
}
