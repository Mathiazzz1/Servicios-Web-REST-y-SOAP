package com.logitrack.distribution.service;

import com.logitrack.distribution.dto.PaymentDTO;
import com.logitrack.distribution.dto.PaymentRequestDTO;
import com.logitrack.distribution.entity.OrderEntity;
import com.logitrack.distribution.entity.Payment;
import com.logitrack.distribution.exception.BusinessException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Stateless
public class PaymentService {

    @PersistenceContext(unitName = "logitrackPU")
    private EntityManager em;

    public PaymentDTO registerPayment(PaymentRequestDTO request) {
        OrderEntity order = em.find(OrderEntity.class, request.getOrderId());
        if (order == null) {
            throw new BusinessException("Order not found: " + request.getOrderId());
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Amount must be greater than zero");
        }
        BigDecimal paid = getTotalPaid(order);
        BigDecimal pending = order.getTotalAmount().subtract(paid);
        if (request.getAmount().compareTo(pending) > 0) {
            throw new BusinessException("Payment exceeds pending amount");
        }
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(request.getAmount());
        payment.setMethod(request.getMethod());
        payment.setPaymentDate(LocalDateTime.now());
        order.addPayment(payment);
        if (request.getAmount().compareTo(pending) == 0) {
            order.setStatus("Completed");
        }
        em.persist(payment);
        return toDTO(payment);
    }

    public List<PaymentDTO> findByOrder(Long orderId) {
        TypedQuery<Payment> q = em.createQuery("SELECT p FROM Payment p WHERE p.order.orderId = :orderId ORDER BY p.paymentDate", Payment.class);
        q.setParameter("orderId", orderId);
        return q.getResultList().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public BigDecimal getTotalPaid(OrderEntity order) {
        TypedQuery<BigDecimal> q = em.createQuery("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.order = :order", BigDecimal.class);
        q.setParameter("order", order);
        BigDecimal result = q.getSingleResult();
        if (result == null) {
            return BigDecimal.ZERO;
        }
        return result;
    }

    private PaymentDTO toDTO(Payment payment) {
        return new PaymentDTO(payment.getPaymentId(), payment.getOrder().getOrderId(), payment.getPaymentDate(), payment.getAmount(), payment.getMethod());
    }
}
