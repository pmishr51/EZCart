package com.ezcart.service;

import com.ezcart.domain.OrderDetails;
import com.ezcart.dto.Dtos.CountResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

  public void sendOrderAccepted(OrderDetails order) {
    log.info(
        "SES EMAIL: Order #{} accepted email queued for {}",
        order.getId(),
        order.getUser().getEmail());

    log.info(
        "SNS EVENT: order.accepted published for order #{}",
        order.getId());
  }

  public void sendDailyOrderSummary(CountResponse counts) {
    log.info(
        "SES EMAIL: Daily order summary queued. placed={}, accepted={}, cancelled={}",
        counts.placed(),
        counts.accepted(),
        counts.cancelled());

    log.info(
        "SNS EVENT: daily.order.summary published. placed={}, accepted={}, cancelled={}",
        counts.placed(),
        counts.accepted(),
        counts.cancelled());
  }
}