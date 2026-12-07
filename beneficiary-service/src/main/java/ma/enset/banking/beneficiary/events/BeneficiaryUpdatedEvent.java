package ma.enset.banking.beneficiary.events;

import ma.enset.banking.beneficiary.aggregates.PersonType;

import java.util.UUID;

public record BeneficiaryUpdatedEvent(UUID id, String nom, String prenom, String rib, PersonType typePersonne) {
}
