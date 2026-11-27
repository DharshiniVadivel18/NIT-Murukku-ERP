package com.nitc.murukku.master.service;

import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.master.dto.ProductRequest;
import com.nitc.murukku.master.dto.ProductResponse;
import com.nitc.murukku.master.entity.Product;
import com.nitc.murukku.master.entity.ProductCategory;
import com.nitc.murukku.master.entity.ProductPrice;
import com.nitc.murukku.master.entity.Unit;
import com.nitc.murukku.master.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductCategoryRepository categoryRepository;
    private final UnitRepository unitRepository;
    private final ProductPriceRepository priceRepository;
    private final CustomerPriceRepository customerPriceRepository;

    @Transactional
    public ProductResponse createProduct(ProductRequest req, Long creatorId) {
        if (productRepository.existsBySku(req.sku())) {
            throw AppException.conflict("Product SKU already exists: " + req.sku());
        }
        ProductCategory cat = categoryRepository.findById(req.categoryId())
            .orElseThrow(() -> AppException.notFound("Category not found"));
        Unit unit = unitRepository.findById(req.unitId())
            .orElseThrow(() -> AppException.notFound("Unit not found"));

        Product p = Product.builder()
            .sku(req.sku())
            .name(req.name())
            .category(cat)
            .unit(unit)
            .hsnCode(req.hsnCode())
            .gstRate(req.gstRate())
            .standardSellingPrice(req.standardSellingPrice())
            .createdBy(creatorId)
            .active(true)
            .build();

        Product saved = productRepository.save(p);

        // Record initial price history
        ProductPrice price = ProductPrice.builder()
            .product(saved)
            .price(saved.getStandardSellingPrice())
            .effectiveFrom(LocalDate.now())
            .createdBy(creatorId)
            .build();
        priceRepository.save(price);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        Product p = productRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Product not found: " + id));
        return mapToResponse(p);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> listProducts(Pageable pageable) {
        return PageResponse.of(productRepository.findByActiveTrue(pageable).map(this::mapToResponse));
    }

    @Transactional(readOnly = true)
    public BigDecimal getEffectivePrice(Long productId, Long customerId, LocalDate date) {
        LocalDate effDate = date != null ? date : LocalDate.now();

        if (customerId != null) {
            var custPrice = customerPriceRepository.findCurrentSpecialPrice(customerId, productId, effDate);
            if (custPrice.isPresent()) {
                return custPrice.get().getPrice();
            }
        }

        var prodPrice = priceRepository.findCurrentPrice(productId, effDate);
        if (prodPrice.isPresent()) {
            return prodPrice.get().getPrice();
        }

        Product p = productRepository.findById(productId)
            .orElseThrow(() -> AppException.notFound("Product not found: " + productId));
        return p.getStandardSellingPrice();
    }

    private ProductResponse mapToResponse(Product p) {
        return new ProductResponse(
            p.getId(),
            p.getSku(),
            p.getName(),
            p.getCategory().getId(),
            p.getCategory().getName(),
            p.getUnit().getId(),
            p.getUnit().getSymbol(),
            p.getHSNCode() != null ? p.getHSNCode() : p.getHsnCode(),
            p.getGstRate(),
            p.getStandardSellingPrice(),
            p.isActive()
        );
    }
}
