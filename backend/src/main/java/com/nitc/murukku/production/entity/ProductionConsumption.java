package com.nitc.murukku.production.entity;

import com.nitc.murukku.master.entity.Unit;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "production_consumption", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"run_id", "item_type", "item_id"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductionConsumption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "run_id", nullable = false)
    private ProductionRun run;

    @Column(name = "item_type", nullable = false, length = 15)
    private String itemType; // RAW_MATERIAL or PACKAGING

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "unit_id", nullable = false)
    private Unit unit;

    @Column(name = "standard_qty", nullable = false, precision = 14, scale = 3)
    private BigDecimal standardQty;

    @Column(name = "actual_qty", nullable = false, precision = 14, scale = 3)
    private BigDecimal actualQty;

    @Column(name = "variance_qty", insertable = false, updatable = false)
    private BigDecimal varianceQty;

    @Column(name = "variance_pct", precision = 7, scale = 4)
    private BigDecimal variancePct;

    @Column(name = "is_flagged", nullable = false)
    @Builder.Default
    private boolean isFlagged = false;
}
