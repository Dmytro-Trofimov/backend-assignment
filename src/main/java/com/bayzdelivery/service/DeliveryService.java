package com.bayzdelivery.service;

import com.bayzdelivery.model.dto.TopDeliveryManDTO;
import com.bayzdelivery.model.entity.Delivery;

public interface DeliveryService {

    Delivery save(Delivery delivery);

    Delivery findById(Long deliveryId);

}
