package orionlesh.paymentgateway.model.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import orionlesh.paymentgateway.model.Currency;

import java.math.BigDecimal;

public record CreatePaymentRequest(
        @NotNull Long userId,
        @NotNull @Positive @Digits(integer = 16, fraction = 2) BigDecimal amount,
        @NotNull Currency currency
) {
}
