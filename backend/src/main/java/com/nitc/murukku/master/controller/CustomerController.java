package com.nitc.murukku.master.controller;

import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.master.dto.CustomerRequest;
import com.nitc.murukku.master.dto.CustomerResponse;
import com.nitc.murukku.master.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Customer master and salesman assignments")
public class CustomerController {
    private final CustomerService customerService;

    @GetMapping
    @Operation(summary = "List customers (Salesman sees assigned only; Admin/Owner sees all)")
    public ResponseEntity<PageResponse<CustomerResponse>> list(Pageable pageable, @AuthenticationPrincipal User user) {
        boolean isSalesmanOnly = user.getRoles().stream()
            .allMatch(r -> r.getName().equalsIgnoreCase("ROLE_SALESMAN"));
        if (isSalesmanOnly) {
            return ResponseEntity.ok(customerService.listCustomersForSalesman(user.getId(), pageable));
        }
        return ResponseEntity.ok(customerService.listCustomers(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID")
    public ResponseEntity<CustomerResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomer(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "Create customer")
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest req,
                                                  @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.createCustomer(req, user.getId()));
    }
}
