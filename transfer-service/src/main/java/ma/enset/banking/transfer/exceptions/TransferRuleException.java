package ma.enset.banking.transfer.exceptions;

import org.axonframework.commandhandling.CommandExecutionException;

public class TransferRuleException extends CommandExecutionException {

    public TransferRuleException(Code code, String message) {
        super(message, null, new Details(code, message));
    }

    public enum Code {
        INVALID_TRANSFER,
        INSUFFICIENT_FUNDS
    }

    public record Details(Code code, String message) {
    }
}
