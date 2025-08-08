package com.bayzdelivery.model.dto.response;

import java.time.Instant;

public record DeliveryResponse(
        Long id,
        Instant startTime,
        Instant endTime,
        Double distance,
        Double price,
        Double commission,
        Long deliveryManId,
        Long customerId
) {}
