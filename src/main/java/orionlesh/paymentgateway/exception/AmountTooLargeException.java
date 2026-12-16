package orionlesh.paymentgateway.exception;

import org.springframework.http.HttpStatus;

public class AmountTooLargeException extends DomainException {
    public AmountTooLargeException(String message) {

        super(message, HttpStatus.BAD_REQUEST);
    }
}
