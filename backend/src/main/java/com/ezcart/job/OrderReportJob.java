package com.ezcart.job;

import com.ezcart.dto.Dtos.CountResponse;
import com.ezcart.service.NotificationService;
import com.ezcart.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderReportJob {
    private final OrderService orders;
    private final NotificationService notifications;

    @Scheduled(cron = "0 0 10 * * *", zone = "Asia/Kolkata")
    public void dailyOrderSummary() {
        CountResponse counts = orders.counts();

        log.info("Daily order counts: {}", counts);

        notifications.sendDailyOrderSummary(counts);
    }
}