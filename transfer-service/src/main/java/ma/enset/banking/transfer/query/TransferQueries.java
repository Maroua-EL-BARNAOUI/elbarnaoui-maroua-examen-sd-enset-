package ma.enset.banking.transfer.query;

import ma.enset.banking.transfer.aggregates.TransferStatus;

import java.util.UUID;

public final class TransferQueries {

    private TransferQueries() {
    }

    public record FindAll() {
    }

    public record FindById(UUID id) {
    }

    public record FindByBeneficiary(UUID id) {
    }

    public record FindByStatus(TransferStatus etat) {
    }

    public record FindEvents(UUID id) {
    }
}
