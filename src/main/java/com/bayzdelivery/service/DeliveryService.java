package com.bayzdelivery.service;

import com.bayzdelivery.model.dto.TopDeliveryManDTO;
import com.bayzdelivery.model.entity.Delivery;

import java.time.Instant;
import java.util.List;

public interface DeliveryService {

    Delivery save(Delivery delivery);

    Delivery findById(Long deliveryId);

    List<TopDeliveryManDTO> getTopDeliveryMen(Instant start, Instant end);
}
