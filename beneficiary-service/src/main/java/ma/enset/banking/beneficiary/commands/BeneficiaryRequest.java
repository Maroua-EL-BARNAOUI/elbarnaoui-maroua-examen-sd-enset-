package ma.enset.banking.beneficiary.commands;

import ma.enset.banking.beneficiary.aggregates.PersonType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BeneficiaryRequest(
        @NotBlank(message = "Le nom est obligatoire.") String nom,
        @NotBlank(message = "Le prénom est obligatoire.") String prenom,
        @NotBlank(message = "Le RIB est obligatoire.") String rib,
        @NotNull(message = "Le type de personne est obligatoire.") PersonType typePersonne) {
}
