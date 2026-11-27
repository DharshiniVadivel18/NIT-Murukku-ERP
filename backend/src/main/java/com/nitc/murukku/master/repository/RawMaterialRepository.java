package com.nitc.murukku.master.repository;

import com.nitc.murukku.master.entity.RawMaterial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RawMaterialRepository extends JpaRepository<RawMaterial, Long> {
    Optional<RawMaterial> findBySku(String sku);
    boolean existsBySku(String sku);
    Page<RawMaterial> findByActiveTrue(Pageable pageable);
    Page<RawMaterial> findByMaterialTypeAndActiveTrue(String materialType, Pageable pageable);
}
