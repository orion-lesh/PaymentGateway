package orionlesh.paymentgateway.exception;

import org.springframework.http.HttpStatus;

public class InvalidPaymentStateException extends DomainException {
    public InvalidPaymentStateException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
