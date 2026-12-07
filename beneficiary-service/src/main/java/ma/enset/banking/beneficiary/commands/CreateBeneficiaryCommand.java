package ma.enset.banking.beneficiary.commands;

import ma.enset.banking.beneficiary.aggregates.PersonType;

import java.util.UUID;

public record CreateBeneficiaryCommand(UUID id, String nom, String prenom, String rib, PersonType typePersonne) {
}
