package com.ezcart.service;

import com.ezcart.domain.*;
import com.ezcart.dto.Dtos.*;
import com.ezcart.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {
  private final OrderRepository orders;
  private final ProductRepository products;
  private final UserRepository users;
  private final NotificationService notifications;

  @Transactional
  public OrderResponse placeByUsername(String username, OrderRequest r) {
    User user = users.findByUsername(username)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));

    return place(user, r);
  }

  @Transactional(readOnly = true)
  public List<OrderResponse> mineByUsername(String username) {
    User user = users.findByUsername(username)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));

    return orders.findByUserId(user.getId())
        .stream()
        .map(this::toDto)
        .toList();
  }

  @Transactional
  public OrderResponse place(User user, OrderRequest r) {
    if (user == null) {
      throw new IllegalArgumentException("User must be logged in");
    }

    OrderDetails order = OrderDetails.builder()
        .user(user)
        .status(OrderStatus.PLACED)
        .paymentStatus(PaymentStatus.UNPAID)
        .total(BigDecimal.ZERO)
        .build();

    BigDecimal total = BigDecimal.ZERO;

    for (OrderItemRequest itemRequest : r.items()) {
      Product product = products.findById(itemRequest.productId())
          .orElseThrow(() -> new IllegalArgumentException("Product not found"));

      ProductInventory inventory = product.getInventory();

      if (inventory.getQuantity() < itemRequest.quantity()) {
        throw new IllegalArgumentException("Insufficient stock for " + product.getName());
      }

      inventory.setQuantity(inventory.getQuantity() - itemRequest.quantity());

      OrderItem item = OrderItem.builder()
          .order(order)
          .product(product)
          .quantity(itemRequest.quantity())
          .unitPrice(product.getPrice())
          .build();

      order.getItems().add(item);

      total = total.add(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));
    }

    order.setTotal(total);

    OrderDetails saved = orders.save(order);

    return toDto(saved);
  }

  @Transactional(readOnly = true)
  public List<OrderResponse> mine(User user) {
    if (user == null) {
      throw new IllegalArgumentException("User must be logged in");
    }

    return orders.findByUserId(user.getId())
        .stream()
        .map(this::toDto)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<OrderResponse> all() {
    return orders.findAll()
        .stream()
        .map(this::toDto)
        .toList();
  }

  @Transactional
  public OrderResponse updateStatus(Long id, OrderStatus status) {
    OrderDetails order = orders.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Order not found"));

    order.setStatus(status);

    if (status == OrderStatus.ACCEPTED) {
      notifications.sendOrderAccepted(order);
    }

    return toDto(order);
  }

  @Transactional(readOnly = true)
  public CountResponse counts() {
    return new CountResponse(
        orders.countByStatus(OrderStatus.PLACED),
        orders.countByStatus(OrderStatus.ACCEPTED),
        orders.countByStatus(OrderStatus.CANCELLED));
  }

  @Transactional
  public void markPaid(String razorpayOrderId) {
    orders.findByRazorpayOrderId(razorpayOrderId).ifPresent(order -> {
      order.setPaymentStatus(PaymentStatus.PAID);
      order.setStatus(OrderStatus.PLACED);
    });
  }

  private OrderResponse toDto(OrderDetails order) {
    List<OrderItemResponse> items = order.getItems()
        .stream()
        .map(item -> new OrderItemResponse(
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getQuantity(),
            item.getUnitPrice()))
        .toList();

    return new OrderResponse(
        order.getId(),
        order.getTotal(),
        order.getStatus(),
        order.getPaymentStatus(),
        items);
  }
}