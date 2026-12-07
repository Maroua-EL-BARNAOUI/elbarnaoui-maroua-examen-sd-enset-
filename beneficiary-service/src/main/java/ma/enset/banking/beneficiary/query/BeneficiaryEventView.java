package ma.enset.banking.beneficiary.query;

import java.time.Instant;

public record BeneficiaryEventView(long sequence, Instant timestamp, String type, Object data) {
}
