package ma.enset.banking.transfer.exceptions;

import org.axonframework.commandhandling.CommandExecutionException;

import java.util.Optional;

public class TransferRuleException extends CommandExecutionException {

    public TransferRuleException(Code code, String message) {
        super(message, null, new Details(code, message));
    }

    public static Optional<Details> findDetails(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof CommandExecutionException command
                    && command.getDetails().orElse(null) instanceof Details details) {
                return Optional.of(details);
            }
        }
        return Optional.empty();
    }

    public enum Code {
        INVALID_TRANSFER,
        INSUFFICIENT_FUNDS,
        INVALID_TRANSITION
    }

    public record Details(Code code, String message) {
    }
}
