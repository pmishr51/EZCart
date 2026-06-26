package com.ezcart.dto;

import com.ezcart.domain.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import java.util.*;

public class Dtos {
    public record SignupRequest(@NotBlank String username, @NotBlank String password, @Email String email,
            @NotBlank String firstName, @NotBlank String lastName, @NotBlank String telephone) {
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    public record AuthUser(Long id, String username, String firstName, String lastName, String email, Role role) {
    }

    public record AuthResponse(String token, AuthUser user) {
    }

    public record ProductRequest(@NotBlank String name, @NotBlank String category, @NotNull BigDecimal price,
            @NotNull Integer stock) {
    }

    public record ProductResponse(Long id, String name, String category, BigDecimal price, Integer stock) {
    }

    public record OrderItemRequest(
            @NotNull Long productId,
            @Min(1) Integer quantity) {
    }

    public record OrderRequest(
            @NotEmpty List<@Valid OrderItemRequest> items) {
    }

    public record OrderItemResponse(Long productId, String productName, Integer quantity, BigDecimal price) {
    }

    public record OrderResponse(Long id, BigDecimal total, OrderStatus status, PaymentStatus paymentStatus,
            List<OrderItemResponse> items) {
    }

    public record StatusRequest(@NotNull OrderStatus status) {
    }

    public record CountResponse(long placed, long accepted, long cancelled) {
    }

    public record PaymentOrderRequest(@NotNull Long orderId) {
    }

    public record PaymentOrderResponse(String razorpayOrderId, BigDecimal amount, String currency) {
    }

    public record CartItemRequest(
            @NotNull Long productId,
            @Min(1) Integer quantity) {
    }

    public record CartItemResponse(
            Long productId,
            String productName,
            Integer quantity,
            BigDecimal price) {
    }

    public record CartResponse(
            Long id,
            List<CartItemResponse> items,
            BigDecimal total) {
    }
}
