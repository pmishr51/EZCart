package com.ezcart.repository;

import com.ezcart.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface OrderRepository extends JpaRepository<OrderDetails, Long> {
    List<OrderDetails> findByUserId(Long userId);

    long countByStatus(OrderStatus status);

    Optional<OrderDetails> findByRazorpayOrderId(String razorpayOrderId);
}
