package orionlesh.paymentgateway.model.dto;

public record CreatePaymentResponse(
        PaymentDto payment,
        String clientSecret   // frontend uses it to confirm the payment with Stripe.js
) {
}