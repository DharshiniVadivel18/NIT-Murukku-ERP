package com.nitc.murukku.master.service;

import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.master.dto.CustomerRequest;
import com.nitc.murukku.master.dto.CustomerResponse;
import com.nitc.murukku.master.entity.Customer;
import com.nitc.murukku.master.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest req, Long creatorId) {
        Customer c = Customer.builder()
            .name(req.name())
            .gstin(req.gstin())
            .stateCode(req.stateCode())
            .address(req.address())
            .phone(req.phone())
            .email(req.email())
            .createdBy(creatorId)
            .active(true)
            .build();
        return mapToResponse(customerRepository.save(c));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        Customer c = customerRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Customer not found: " + id));
        return mapToResponse(c);
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> listCustomers(Pageable pageable) {
        return PageResponse.of(customerRepository.findByActiveTrue(pageable).map(this::mapToResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> listCustomersForSalesman(Long salesmanId, Pageable pageable) {
        return PageResponse.of(customerRepository.findAssignedToSalesman(salesmanId, pageable).map(this::mapToResponse));
    }

    public CustomerResponse mapToResponse(Customer c) {
        return new CustomerResponse(
            c.getId(), c.getName(), c.getGstin(), c.getStateCode(),
            c.getAddress(), c.getPhone(), c.getEmail(), c.isActive()
        );
    }
}
