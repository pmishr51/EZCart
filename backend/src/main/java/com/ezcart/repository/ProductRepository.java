package com.ezcart.repository;

import com.ezcart.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByDeletedAtIsNull();

    List<Product> findByDeletedAtIsNullAndNameContainingIgnoreCase(String name);

    List<Product> findByDeletedAtIsNullAndCategoryNameIgnoreCase(String categoryName);
}