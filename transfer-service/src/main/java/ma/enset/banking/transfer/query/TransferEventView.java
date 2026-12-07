package ma.enset.banking.transfer.query;

import java.time.Instant;

public record TransferEventView(long sequence, Instant timestamp, String type, Object data) {
}
