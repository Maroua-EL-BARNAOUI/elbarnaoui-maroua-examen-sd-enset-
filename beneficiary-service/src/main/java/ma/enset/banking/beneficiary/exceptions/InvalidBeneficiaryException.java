package ma.enset.banking.beneficiary.exceptions;

import org.axonframework.commandhandling.CommandExecutionException;

public class InvalidBeneficiaryException extends CommandExecutionException {

    public InvalidBeneficiaryException(String message) {
        super(message, null, new Details(message));
    }

    public record Details(String message) {
    }
}
