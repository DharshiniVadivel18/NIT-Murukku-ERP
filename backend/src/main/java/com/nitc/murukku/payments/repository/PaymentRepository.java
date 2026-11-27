package com.nitc.murukku.payments.repository;

import com.nitc.murukku.payments.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByIdempotencyKey(String key);
    Page<Payment> findByPaymentDateBetweenOrderByPaymentDateDesc(LocalDate from, LocalDate to, Pageable pageable);
}
