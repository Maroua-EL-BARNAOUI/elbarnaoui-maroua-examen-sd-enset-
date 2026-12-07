package ma.enset.banking.transfer.query;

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

    public record FindEvents(UUID id) {
    }
}
