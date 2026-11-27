package com.nitc.murukku.billing.service;

import com.nitc.murukku.billing.entity.InvoiceSequence;
import com.nitc.murukku.billing.repository.InvoiceSequenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class InvoiceNumberService {
    private final InvoiceSequenceRepository sequenceRepository;

    public int getFinancialYear(LocalDate date) {
        int year = date.getYear();
        // Indian Financial Year: April 1 to March 31
        return date.getMonthValue() >= 4 ? year : year - 1;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public String generateNextInvoiceNumber(LocalDate date) {
        int fy = getFinancialYear(date);
        int nextYearShort = (fy + 1) % 100;
        String fyStr = fy + "-" + String.format("%02d", nextYearShort);

        InvoiceSequence seq = sequenceRepository.findByFinancialYearForUpdate(fy)
            .orElseGet(() -> InvoiceSequence.builder().financialYear(fy).lastNumber(0).build());

        int nextNum = seq.getLastNumber() + 1;
        seq.setLastNumber(nextNum);
        sequenceRepository.save(seq);

        return String.format("INV/%s/%04d", fyStr, nextNum);
    }
}
