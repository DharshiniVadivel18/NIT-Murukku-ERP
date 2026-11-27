package com.nitc.murukku.bom.entity;

import com.nitc.murukku.master.entity.Unit;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "bom_items")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BomItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bom_id", nullable = false)
    private Bom bom;

    @Column(name = "item_type", nullable = false, length = 15)
    private String itemType; // RAW_MATERIAL or PACKAGING

    @Column(name = "item_id", nullable = false)
    private Long itemId; // raw_materials id

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "unit_id", nullable = false)
    private Unit unit;

    @Column(name = "standard_qty", nullable = false, precision = 14, scale = 3)
    private BigDecimal standardQty;
}
