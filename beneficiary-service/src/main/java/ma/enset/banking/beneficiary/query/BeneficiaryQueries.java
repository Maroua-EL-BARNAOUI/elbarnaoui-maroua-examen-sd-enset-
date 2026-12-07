package ma.enset.banking.beneficiary.query;

import java.util.UUID;

public final class BeneficiaryQueries {

    private BeneficiaryQueries() {
    }

    public record FindAll() {
    }

    public record FindById(UUID id) {
    }

    public record FindEvents(UUID id) {
    }
}
