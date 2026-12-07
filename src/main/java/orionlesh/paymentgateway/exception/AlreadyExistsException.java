package orionlesh.paymentgateway.exception;

import org.springframework.http.HttpStatus;

public class AlreadyExistsException extends DomainException {
    public AlreadyExistsException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
