package orionlesh.paymentgateway.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import orionlesh.paymentgateway.exception.InvalidPaymentStateException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter
@NoArgsConstructor
public class PaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    // no setter on purpose: status can only be changed via changeStatus()
    @Column(name = "status", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // optimistic locking: concurrent updates fail instead of silently overwriting each other
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "currency", nullable = false, length = 3)
    @Enumerated(EnumType.STRING)
    private Currency currency;

    @Column(name = "idempotency_key", unique = true)
    private String idempotencyKey;

    @Column(name = "stripe_payment_intent_id", unique = true)
    private String stripePaymentIntentId;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    public PaymentEntity(Long userId, BigDecimal amount, Currency currency, String idempotencyKey) {
        this.userId = userId;
        this.amount = amount;
        this.currency = currency;
        this.idempotencyKey = idempotencyKey;
        this.paymentStatus = PaymentStatus.PENDING;
    }

    public void changeStatus(PaymentStatus target) {
        if (paymentStatus == target) {
            return; // idempotent: a duplicate event (e.g. repeated webhook) is not an error
        }
        if (!paymentStatus.canTransitionTo(target)) {
            throw new InvalidPaymentStateException(
                    "Cannot change status of payment " + paymentId + " from " + paymentStatus + " to " + target);
        }
        this.paymentStatus = target;
    }
    public void attachProviderPayment(String stripePaymentIntentId) {
        if (this.stripePaymentIntentId == null) {
            this.stripePaymentIntentId = stripePaymentIntentId;
        } else if (!this.stripePaymentIntentId.equals(stripePaymentIntentId)) {
            throw new IllegalStateException("Payment " + paymentId + " is already linked to " + this.stripePaymentIntentId);
        }
    }
}