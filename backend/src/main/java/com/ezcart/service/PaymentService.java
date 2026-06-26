package com.ezcart.service;

import com.ezcart.domain.*;
import com.ezcart.dto.Dtos.*;
import com.ezcart.repository.OrderRepository;
import com.ezcart.repository.UserRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentService {
  private final OrderRepository orders;
  private final UserRepository users;

  @Value("${razorpay.key.id}")
  private String keyId;

  @Value("${razorpay.key.secret}")
  private String keySecret;

  public PaymentOrderResponse createOrderByUsername(String username, PaymentOrderRequest r) {
    User user = users.findByUsername(username)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));

    return createOrder(user, r);
  }

  public PaymentOrderResponse createOrder(User user, PaymentOrderRequest r) {
    try {
      OrderDetails order = orders.findById(r.orderId())
          .orElseThrow(() -> new IllegalArgumentException("Order not found"));

      if (!order.getUser().getId().equals(user.getId())) {
        throw new IllegalArgumentException("You cannot pay for this order");
      }

      RazorpayClient client = new RazorpayClient(keyId, keySecret);

      JSONObject options = new JSONObject();
      options.put("amount", order.getTotal().multiply(BigDecimal.valueOf(100)).intValue());
      options.put("currency", "INR");
      options.put("receipt", "ezcart_order_" + order.getId());

      Order razorpayOrder = client.orders.create(options);

      String razorpayOrderId = razorpayOrder.get("id");

      order.setRazorpayOrderId(razorpayOrderId);
      order.setPaymentStatus(PaymentStatus.CREATED);
      orders.save(order);

      return new PaymentOrderResponse(
          razorpayOrderId,
          order.getTotal(),
          "INR");
    } catch (Exception e) {
      throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage());
    }
  }
}