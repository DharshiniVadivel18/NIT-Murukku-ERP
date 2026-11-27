package com.nitc.murukku.billing.repository;

import com.nitc.murukku.billing.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByIdempotencyKey(String key);
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    Optional<Invoice> findByOrderId(Long orderId);

    Page<Invoice> findByInvoiceDateBetweenOrderByInvoiceDateDesc(LocalDate from, LocalDate to, Pageable pageable);
    List<Invoice> findByCustomerIdAndStatus(Long customerId, String status);
}
