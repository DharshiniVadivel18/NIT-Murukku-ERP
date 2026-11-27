package com.nitc.murukku.costing.entity;

import com.nitc.murukku.production.entity.ProductionRun;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "production_costs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductionCost {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "run_id", nullable = false, unique = true)
    private ProductionRun run;

    @Column(name = "raw_material_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal rawMaterialCost;

    @Column(name = "packaging_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal packagingCost;

    @Column(name = "labour_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal labourCost;

    @Column(name = "energy_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal energyCost;

    @Column(name = "total_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalCost;

    @Column(name = "good_output", nullable = false, precision = 14, scale = 3)
    private BigDecimal goodOutput;

    @Column(name = "cost_per_good_packet", precision = 14, scale = 4)
    private BigDecimal costPerGoodPacket;

    @Column(name = "selling_price_per_packet", precision = 14, scale = 2)
    private BigDecimal sellingPricePerPacket;

    @Column(name = "profit_per_packet", precision = 14, scale = 4)
    private BigDecimal profitPerPacket;

    @Column(name = "margin_pct", precision = 7, scale = 4)
    private BigDecimal marginPct;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
