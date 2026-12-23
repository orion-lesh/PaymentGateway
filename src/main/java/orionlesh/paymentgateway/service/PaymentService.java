package orionlesh.paymentgateway.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import orionlesh.paymentgateway.exception.AmountTooLargeException;
import orionlesh.paymentgateway.exception.NotFoundException;
import orionlesh.paymentgateway.model.PaymentEntity;
import orionlesh.paymentgateway.model.PaymentStatus;
import orionlesh.paymentgateway.model.dto.CreatePaymentRequest;
import orionlesh.paymentgateway.model.dto.PaymentDto;
import orionlesh.paymentgateway.model.dto.PaymentEntityMapper;
import orionlesh.paymentgateway.repository.PaymentRepository;
import orionlesh.paymentgateway.repository.UserRepository;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("100000.00");

    private final PaymentRepository paymentRepository;
    private final PaymentEntityMapper paymentEntityMapper;
    private final UserRepository userRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          PaymentEntityMapper paymentEntityMapper,
                          UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.paymentEntityMapper = paymentEntityMapper;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PaymentDto getPayment(Long id) {
        return paymentEntityMapper.convertEntityToDto(findPaymentOrThrow(id));
    }

    @Transactional
    public PaymentDto createPayment(CreatePaymentRequest request) {
        // cheap validation first, DB query second
        if (request.amount().compareTo(MAX_AMOUNT) > 0) {
            throw new AmountTooLargeException("Amount must not exceed " + MAX_AMOUNT);
        }
        if (!userRepository.existsById(request.userId())) {
            throw new NotFoundException("User with id " + request.userId() + " not found");
        }
        PaymentEntity payment = paymentRepository.save(new PaymentEntity(request.userId(), request.amount()));
        return paymentEntityMapper.convertEntityToDto(payment);
    }

    /** Action initiated by the user. */
    @Transactional
    public PaymentDto cancelPayment(Long id) {
        PaymentEntity payment = findPaymentOrThrow(id);
        payment.changeStatus(PaymentStatus.CANCELED);
        // no save() needed: the entity is managed, Hibernate flushes the change on commit (dirty checking)
        return paymentEntityMapper.convertEntityToDto(payment);
    }

    /** Status change reported by the payment provider (Stripe webhook later). */
    @Transactional
    public PaymentDto updateStatusFromProvider(Long id, PaymentStatus target) {
        PaymentEntity payment = findPaymentOrThrow(id);
        payment.changeStatus(target);
        return paymentEntityMapper.convertEntityToDto(payment);
    }

    private PaymentEntity findPaymentOrThrow(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Payment with id " + id + " not found"));
    }
}