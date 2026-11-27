package com.nitc.murukku.master.repository;

import com.nitc.murukku.master.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Page<Customer> findByActiveTrue(Pageable pageable);

    @Query(value = """
        SELECT c.* FROM customers c
        INNER JOIN salesman_customers sc ON sc.customer_id = c.id
        WHERE sc.salesman_id = :salesmanId
          AND c.active = true
          AND (sc.assigned_to IS NULL OR sc.assigned_to >= CURRENT_DATE)
    """, countQuery = """
        SELECT count(c.id) FROM customers c
        INNER JOIN salesman_customers sc ON sc.customer_id = c.id
        WHERE sc.salesman_id = :salesmanId
          AND c.active = true
          AND (sc.assigned_to IS NULL OR sc.assigned_to >= CURRENT_DATE)
    """, nativeQuery = true)
    Page<Customer> findAssignedToSalesman(@Param("salesmanId") Long salesmanId, Pageable pageable);
}
