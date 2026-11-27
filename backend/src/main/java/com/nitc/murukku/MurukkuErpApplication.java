package com.nitc.murukku;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Order-to-Audit Management System
 * South Indian Snacks Manufacturer (Murukku)
 * Centre for Digital Infrastructure, NIT Tiruchirappalli
 */
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "springSecurityAuditorAware")
@EnableTransactionManagement
@EnableAsync
public class MurukkuErpApplication {

    public static void main(String[] args) {
        SpringApplication.run(MurukkuErpApplication.class, args);
    }
}
