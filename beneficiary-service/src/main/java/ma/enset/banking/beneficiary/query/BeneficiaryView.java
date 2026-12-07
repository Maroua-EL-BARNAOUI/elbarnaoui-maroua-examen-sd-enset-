package ma.enset.banking.beneficiary.query;

import ma.enset.banking.beneficiary.aggregates.PersonType;

import java.util.UUID;

public record BeneficiaryView(UUID id, String nom, String prenom, String rib, PersonType typePersonne) {
}
