package com.nitc.murukku.bom.repository;

import com.nitc.murukku.bom.entity.Bom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BomRepository extends JpaRepository<Bom, Long> {
    Optional<Bom> findByProductIdAndIsCurrentTrue(Long productId);

    List<Bom> findByProductIdOrderByVersionNumberDesc(Long productId);

    @Query("SELECT COALESCE(MAX(b.versionNumber), 0) FROM Bom b WHERE b.product.id = :productId")
    int getMaxVersionNumber(@Param("productId") Long productId);
}
