package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepo;

    public PaymentEntity processPayment(PaymentRequest paymentRequest) {
        PaymentEntity payment = new PaymentEntity();
        payment.setEventType(paymentRequest.getEventType());
        payment.setAmount(paymentRequest.getFinalAmount());
        payment.setTransactionId(paymentRequest.getTransactionId());
        payment.setPaymentDate(LocalDateTime.now());
        
        return paymentRepo.save(payment);
    }
}