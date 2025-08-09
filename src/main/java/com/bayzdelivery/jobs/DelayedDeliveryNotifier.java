package com.bayzdelivery.jobs;

import com.bayzdelivery.model.entity.Delivery;
import com.bayzdelivery.repositories.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DelayedDeliveryNotifier {

    private final DeliveryRepository deliveryRepository;
    private static final Logger LOG = LoggerFactory.getLogger(DelayedDeliveryNotifier.class);
    static final int MAX_DELIVERY_DURATION_MINUTES = 45;
    /**
     *  Use this method for the TASK 3
     */
    @Scheduled(fixedDelay = 30000)
    public void checkDelayedDeliveries() {
        List<Delivery> delayed = deliveryRepository.findActiveDeliveriesLongerThan(MAX_DELIVERY_DURATION_MINUTES);
        delayed.forEach(d -> notifyCustomerSupportAsync(d.getId()));
    }



    /**
     * This method should be called to notify customer support team
     * It just writes notification on console but it may be email or push notification in real.
     * So that this method should run in an async way.
     */
    @Async
    public void notifyCustomerSupportAsync(Long deliveryId) {
        LOG.warn("ALERT: Delivery {} took longer than 45 minutes. Notify customer support.", deliveryId);
    }
}
