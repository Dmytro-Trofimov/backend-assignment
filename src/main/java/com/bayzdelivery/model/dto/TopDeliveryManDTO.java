package com.bayzdelivery.model.dto;

public record TopDeliveryManDTO(
        Long id,
        String name,
        Double totalCommission,
        Double averageCommission,
        Long deliveriesCount
) {
}
