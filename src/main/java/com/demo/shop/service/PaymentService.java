package com.demo.shop.service;

import com.demo.shop.dto.PaymentRequest;
import com.demo.shop.entity.Order;
import com.demo.shop.entity.OrderStatus;
import com.demo.shop.entity.Payment;
import com.demo.shop.entity.PaymentStatus;
import com.demo.shop.exception.BusinessException;
import com.demo.shop.exception.ResourceNotFoundException;
import com.demo.shop.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderService orderService;

    public PaymentService(PaymentRepository paymentRepository, OrderService orderService) {
        this.paymentRepository = paymentRepository;
        this.orderService = orderService;
    }

    @Transactional(readOnly = true)
    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Payment findById(Long id) {
        Payment payment = paymentRepository.findById(id).orElse(null);
        if (payment == null) {
            throw new ResourceNotFoundException("Payment", id);
        }
        return payment;
    }

    @Transactional(readOnly = true)
    public Payment findByOrder(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        if (payment == null) {
            throw new ResourceNotFoundException("Payment for order", orderId);
        }
        return payment;
    }

    /** Simulated payment: always succeeds and moves the order to PAID. */
    public Payment pay(PaymentRequest request) {
        Order order = orderService.findById(request.getOrderId());
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new BusinessException("Order " + order.getId() + " is not payable in status " + order.getStatus());
        }
        if (paymentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new BusinessException("Order " + order.getId() + " already has a payment");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setMethod(request.getMethod().toUpperCase());
        payment.setTransactionRef("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        payment.setStatus(PaymentStatus.COMPLETED);

        orderService.updateStatus(order.getId(), OrderStatus.PAID);
        return paymentRepository.save(payment);
    }

    /** Refunds a completed payment and cancels the order (stock is released). */
    public Payment refund(Long paymentId) {
        Payment payment = findById(paymentId);
        if (payment.getStatus() != PaymentStatus.COMPLETED) {
            throw new BusinessException("Only completed payments can be refunded");
        }
        orderService.cancel(payment.getOrder().getId());
        payment.setStatus(PaymentStatus.REFUNDED);
        return paymentRepository.save(payment);
    }
}
