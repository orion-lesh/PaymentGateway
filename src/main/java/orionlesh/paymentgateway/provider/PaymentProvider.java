package orionlesh.paymentgateway.provider;

import orionlesh.paymentgateway.model.Currency;

import java.math.BigDecimal;

public interface PaymentProvider {
    ProviderPayment createPayment(Long paymentId, BigDecimal amount, Currency currency, String idempotencyKey);
}