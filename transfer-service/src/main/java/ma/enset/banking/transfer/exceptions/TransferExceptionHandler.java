package ma.enset.banking.transfer.exceptions;

import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.CompletionException;

@RestControllerAdvice
public class TransferExceptionHandler {

    @ExceptionHandler({CommandExecutionException.class, AggregateNotFoundException.class, CompletionException.class})
    ProblemDetail handleAxon(RuntimeException exception) {
        var details = TransferRuleException.findDetails(exception);
        if (details.isPresent()) {
            var violation = details.get();
            HttpStatus status = violation.code() == TransferRuleException.Code.INVALID_TRANSITION
                    ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;
            return ProblemDetail.forStatusAndDetail(status, violation.message());
        }
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof AggregateNotFoundException) {
                return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Virement introuvable.");
            }
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Le traitement du virement a échoué.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        var error = exception.getBindingResult().getFieldError();
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                error == null ? "Les données sont invalides." : error.getDefaultMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail handleMalformedRequest(Exception exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Le format des données ou de l’identifiant est invalide.");
    }

    @ExceptionHandler(ResponseStatusException.class)
    ProblemDetail handleStatus(ResponseStatusException exception) {
        return exception.getBody();
    }
}
