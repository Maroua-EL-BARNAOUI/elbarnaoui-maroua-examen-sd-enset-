package ma.enset.banking.transfer.commands;

import ma.enset.banking.transfer.aggregates.TransferType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferRequest(
        @NotNull(message = "Le bénéficiaire est obligatoire.") UUID beneficiaryId,
        @NotNull(message = "Le RIB source est obligatoire.")
        @Pattern(regexp = "[0-9]{24}", message = "Le RIB source doit contenir 24 chiffres.") String ribSource,
        @NotNull(message = "Le montant est obligatoire.") BigDecimal montant,
        String description,
        Instant date,
        @NotNull(message = "Le type de virement est obligatoire.") TransferType type) {
}
