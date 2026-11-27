package com.nitc.murukku.production.entity;

import com.nitc.murukku.bom.entity.Bom;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "production_runs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductionRun {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "bom_id", nullable = false)
    private Bom bom;

    @Column(name = "run_date", nullable = false)
    private LocalDate runDate;

    @Column(name = "planned_batches", nullable = false)
    @Builder.Default
    private int plannedBatches = 1;

    @Column(name = "planned_output", nullable = false, precision = 14, scale = 3)
    private BigDecimal plannedOutput;

    @Column(name = "good_output", precision = 14, scale = 3)
    private BigDecimal goodOutput;

    @Column(name = "damaged_output", nullable = false, precision = 14, scale = 3)
    @Builder.Default
    private BigDecimal damagedOutput = BigDecimal.ZERO;

    @Column(name = "yield_pct", precision = 7, scale = 4)
    private BigDecimal yieldPct;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "PLANNED"; // PLANNED, IN_PROGRESS, COMPLETED, CANCELLED

    @Column(name = "created_by")
    private Long createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "run", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<ProductionConsumption> consumptions = new ArrayList<>();
}
