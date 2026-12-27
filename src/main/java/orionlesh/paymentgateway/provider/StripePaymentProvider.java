package orionlesh.paymentgateway.provider;

import com.stripe.StripeClient;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.net.RequestOptions;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.stereotype.Component;
import orionlesh.paymentgateway.config.StripeProperties;
import orionlesh.paymentgateway.exception.PaymentProviderException;
import orionlesh.paymentgateway.model.Currency;

import java.math.BigDecimal;

@Component
public class StripePaymentProvider implements PaymentProvider {

    private final StripeClient stripe;

    public StripePaymentProvider(StripeProperties properties) {
        this.stripe = new StripeClient(properties.secretKey());
    }

    @Override
    public ProviderPayment createPayment(Long paymentId, BigDecimal amount, Currency currency, String idempotencyKey) {
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amount.movePointRight(2).longValueExact())   // 12.50 -> 1250
                .setCurrency(currency.name().toLowerCase())
                .putMetadata("paymentId", paymentId.toString())          // webhook will use it to find our payment
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .setAllowRedirects(PaymentIntentCreateParams.AutomaticPaymentMethods.AllowRedirects.NEVER)
                                .build())
                .build();

        // same idempotency key -> Stripe returns the same PaymentIntent instead of creating a second one
        RequestOptions options = RequestOptions.builder().setIdempotencyKey(idempotencyKey).build();

        try {
            PaymentIntent intent = stripe.v1().paymentIntents().create(params, options);
            return new ProviderPayment(intent.getId(), intent.getClientSecret());
        } catch (StripeException e) {
            throw new PaymentProviderException("Payment provider error: " + e.getMessage(), e);
        }
    }
}