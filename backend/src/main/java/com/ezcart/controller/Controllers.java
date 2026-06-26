package com.ezcart.controller;

import com.ezcart.domain.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.ezcart.dto.Dtos.*;
import com.ezcart.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
class AuthController {
    private final AuthService auth;

    @PostMapping("/signup")
    AuthResponse signup(@Valid @RequestBody SignupRequest r) {
        return auth.signup(r);
    }

    @PostMapping("/login")
    AuthResponse login(@Valid @RequestBody LoginRequest r) {
        return auth.login(r);
    }
}

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
class ProductController {
    private final ProductService products;

    @GetMapping
    List<ProductResponse> list() {
        return products.list();
    }

    @GetMapping("/{id}")
    ProductResponse getById(@PathVariable Long id) {
        return products.getById(id);
    }

    @GetMapping("/search")
    List<ProductResponse> search(@RequestParam String q) {
        return products.search(q);
    }

    @GetMapping("/category/{category}")
    List<ProductResponse> byCategory(@PathVariable String category) {
        return products.byCategory(category);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    ProductResponse add(@Valid @RequestBody ProductRequest r) {
        return products.add(r);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest r) {
        return products.update(id, r);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}/stock")
    ProductResponse updateStock(@PathVariable Long id, @RequestParam Integer stock) {
        return products.updateStock(id, stock);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    void delete(@PathVariable Long id) {
        products.delete(id);
    }
}

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
class OrderController {
    private final OrderService orders;

    @PostMapping
    OrderResponse place(@AuthenticationPrincipal User user, @Valid @RequestBody OrderRequest r) {
        return orders.place(user, r);
    }

    @GetMapping("/me")
    List<OrderResponse> mine(@AuthenticationPrincipal User user) {
        return orders.mine(user);
    }
}

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
class AdminController {
    private final OrderService orders;

    @GetMapping("/orders")
    List<OrderResponse> all() {
        return orders.all();
    }

    @PatchMapping("/orders/{id}/status")
    OrderResponse status(@PathVariable Long id, @Valid @RequestBody StatusRequest r) {
        return orders.updateStatus(id, r.status());
    }

    @GetMapping("/orders/counts")
    CountResponse counts() {
        return orders.counts();
    }
}

@RestController
@RequestMapping("/api/payments/razorpay")
@RequiredArgsConstructor
class PaymentController {
    private final PaymentService payments;
    private final OrderService orders;

    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;

    @PostMapping("/order")
    PaymentOrderResponse create(@AuthenticationPrincipal User user, @Valid @RequestBody PaymentOrderRequest r) {
        return payments.createOrder(user, r);
    }

    @PostMapping("/webhook")
    ResponseEntity<?> webhook(
            @RequestHeader("X-Razorpay-Signature") String signature,
            @RequestBody String body) {
        if (!verifySignature(body, signature, webhookSecret)) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid webhook signature"));
        }

        JSONObject json = new JSONObject(body);
        String event = json.getString("event");

        if (!"payment.captured".equals(event)) {
            return ResponseEntity.ok(Map.of("status", "ignored"));
        }

        JSONObject payment = json.getJSONObject("payload")
                .getJSONObject("payment")
                .getJSONObject("entity");

        String razorpayOrderId = payment.getString("order_id");

        orders.markPaid(razorpayOrderId);

        return ResponseEntity.ok(Map.of("status", "verified"));
    }

    private boolean verifySignature(String body, String signature, String secret) {
        try {
            Mac sha256 = Mac.getInstance("HmacSHA256");

            SecretKeySpec key = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256");

            sha256.init(key);

            byte[] hash = sha256.doFinal(body.getBytes(StandardCharsets.UTF_8));
            String generated = HexFormat.of().formatHex(hash);

            return generated.equals(signature);
        } catch (Exception e) {
            return false;
        }
    }
}

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
class CartController {
    private final CartService carts;

    @GetMapping
    CartResponse get(@AuthenticationPrincipal User user) {
        return carts.getCart(user);
    }

    @PostMapping("/items")
    CartResponse add(@AuthenticationPrincipal User user, @Valid @RequestBody CartItemRequest request) {
        return carts.add(user, request);
    }

    @DeleteMapping("/items/{productId}")
    CartResponse remove(@AuthenticationPrincipal User user, @PathVariable Long productId) {
        return carts.remove(user, productId);
    }

    @DeleteMapping
    void clear(@AuthenticationPrincipal User user) {
        carts.clear(user);
    }
}