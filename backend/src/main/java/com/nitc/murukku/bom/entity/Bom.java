package com.nitc.murukku.bom.entity;

import com.nitc.murukku.master.entity.Product;
import com.nitc.murukku.master.entity.Unit;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "boms", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"product_id", "version_number"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Bom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(name = "batch_size", nullable = false)
    @Builder.Default
    private int batchSize = 1;

    @Column(name = "expected_output", nullable = false, precision = 14, scale = 3)
    private BigDecimal expectedOutput;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "output_unit_id", nullable = false)
    private Unit outputUnit;

    @Column(name = "is_current", nullable = false)
    @Builder.Default
    private boolean isCurrent = true;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_by")
    private Long createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "bom", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<BomItem> items = new ArrayList<>();
}
