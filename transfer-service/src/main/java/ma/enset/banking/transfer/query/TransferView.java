package ma.enset.banking.transfer.query;

import ma.enset.banking.transfer.aggregates.TransferStatus;
import ma.enset.banking.transfer.aggregates.TransferType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferView(UUID id, UUID beneficiaryId, String ribSource, BigDecimal montant, String description, Instant date, TransferType type, TransferStatus etat) {
}
