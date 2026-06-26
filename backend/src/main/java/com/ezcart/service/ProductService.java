package com.ezcart.service;

import com.ezcart.domain.*;
import com.ezcart.dto.Dtos.*;
import com.ezcart.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
  private final ProductRepository products;
  private final ProductCategoryRepository categories;

  @Transactional
  public ProductResponse add(ProductRequest r) {
    ProductCategory category = categories.findByNameIgnoreCase(r.category())
        .orElseGet(() -> categories.save(
            ProductCategory.builder()
                .name(r.category())
                .build()));

    Product product = Product.builder()
        .name(r.name())
        .category(category)
        .inventory(ProductInventory.builder()
            .quantity(r.stock())
            .build())
        .price(r.price())
        .build();

    return toDto(products.save(product));
  }

  public List<ProductResponse> list() {
    return products.findByDeletedAtIsNull()
        .stream()
        .map(this::toDto)
        .toList();
  }

  public ProductResponse getById(Long id) {
    Product product = products.findById(id)
        .filter(p -> p.getDeletedAt() == null)
        .orElseThrow(() -> new IllegalArgumentException("Product not found"));

    return toDto(product);
  }

  public List<ProductResponse> search(String q) {
    return products.findByDeletedAtIsNullAndNameContainingIgnoreCase(q)
        .stream()
        .map(this::toDto)
        .toList();
  }

  public List<ProductResponse> byCategory(String category) {
    return products.findByDeletedAtIsNullAndCategoryNameIgnoreCase(category)
        .stream()
        .map(this::toDto)
        .toList();
  }

  @Transactional
  public ProductResponse update(Long id, ProductRequest r) {
    Product product = products.findById(id)
        .filter(p -> p.getDeletedAt() == null)
        .orElseThrow(() -> new IllegalArgumentException("Product not found"));

    ProductCategory category = categories.findByNameIgnoreCase(r.category())
        .orElseGet(() -> categories.save(
            ProductCategory.builder()
                .name(r.category())
                .build()));

    product.setName(r.name());
    product.setCategory(category);
    product.setPrice(r.price());
    product.getInventory().setQuantity(r.stock());

    return toDto(products.save(product));
  }

  @Transactional
  public ProductResponse updateStock(Long id, Integer stock) {
    Product product = products.findById(id)
        .filter(p -> p.getDeletedAt() == null)
        .orElseThrow(() -> new IllegalArgumentException("Product not found"));

    if (stock < 0) {
      throw new IllegalArgumentException("Stock cannot be negative");
    }

    product.getInventory().setQuantity(stock);

    return toDto(products.save(product));
  }

  @Transactional
  public void delete(Long id) {
    Product product = products.findById(id)
        .filter(p -> p.getDeletedAt() == null)
        .orElseThrow(() -> new IllegalArgumentException("Product not found"));

    product.setDeletedAt(Instant.now());
    products.save(product);
  }

  ProductResponse toDto(Product p) {
    return new ProductResponse(
        p.getId(),
        p.getName(),
        p.getCategory().getName(),
        p.getPrice(),
        p.getInventory().getQuantity());
  }
}