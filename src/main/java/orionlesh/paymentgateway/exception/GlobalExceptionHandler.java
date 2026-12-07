package orionlesh.paymentgateway.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiError> handleDomainException(DomainException e, HttpServletRequest request) {
        ApiError body = new ApiError(
                LocalDateTime.now(),
                e.getStatus().value(),
                e.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity
                .status(e.getStatus())
                .body(body);

    }
}
