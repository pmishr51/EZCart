package com.ezcart.service;

import com.ezcart.domain.*;
import com.ezcart.dto.Dtos.*;
import com.ezcart.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository carts;
    private final CartItemRepository cartItems;
    private final ProductRepository products;
    private final UserRepository users;

    public CartResponse getCartByUsername(String username) {
        User user = findUser(username);
        return getCart(user);
    }

    public CartResponse addByUsername(String username, CartItemRequest request) {
        User user = findUser(username);
        return add(user, request);
    }

    public CartResponse removeByUsername(String username, Long productId) {
        User user = findUser(username);
        return remove(user, productId);
    }

    public void clearByUsername(String username) {
        User user = findUser(username);
        clear(user);
    }

    @Transactional
    public CartResponse getCart(User user) {
        Cart cart = getOrCreateCart(user);
        return toDto(cart);
    }

    @Transactional
    public CartResponse add(User user, CartItemRequest request) {
        Cart cart = getOrCreateCart(user);

        Product product = products.findById(request.productId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        if (product.getInventory().getQuantity() < request.quantity()) {
            throw new IllegalArgumentException("Insufficient stock for " + product.getName());
        }

        CartItem item = cartItems.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElse(null);

        if (item == null) {
            item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(request.quantity())
                    .unitPrice(product.getPrice())
                    .build();

            cart.getItems().add(item);
        } else {
            int newQuantity = item.getQuantity() + request.quantity();

            if (product.getInventory().getQuantity() < newQuantity) {
                throw new IllegalArgumentException("Insufficient stock for " + product.getName());
            }

            item.setQuantity(newQuantity);
            item.setUnitPrice(product.getPrice());
        }

        cart.setUpdatedAt(Instant.now());
        carts.save(cart);

        return toDto(cart);
    }

    @Transactional
    public CartResponse remove(User user, Long productId) {
        Cart cart = getOrCreateCart(user);

        cart.getItems().removeIf(item -> item.getProduct().getId().equals(productId));

        cart.setUpdatedAt(Instant.now());
        carts.save(cart);

        return toDto(cart);
    }

    @Transactional
    public void clear(User user) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().clear();
        cart.setUpdatedAt(Instant.now());
        carts.save(cart);
    }

    private User findUser(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private Cart getOrCreateCart(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User must be logged in");
        }

        return carts.findByUserId(user.getId())
                .orElseGet(() -> carts.save(
                        Cart.builder()
                                .user(user)
                                .status("ACTIVE")
                                .build()));
    }

    private CartResponse toDto(Cart cart) {
        List<CartItemResponse> items = cart.getItems()
                .stream()
                .map(item -> new CartItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice()))
                .toList();

        BigDecimal total = items.stream()
                .map(item -> item.price().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                items,
                total);
    }
}