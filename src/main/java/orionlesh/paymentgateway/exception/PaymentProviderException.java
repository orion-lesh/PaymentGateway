package orionlesh.paymentgateway.exception;

import org.springframework.http.HttpStatus;

public class PaymentProviderException extends DomainException {
    public PaymentProviderException(String message, Throwable cause) {
        super(message, HttpStatus.BAD_GATEWAY);
        initCause(cause);
    }
}