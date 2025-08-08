package com.bayzdelivery.model.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeliveryCreateRequest {
        @NotNull
        Instant startTime;
        Instant endTime;
        @Positive
        Double distance;
        @Positive
        Double price;
        @NotNull
        Long deliveryManId;
        @NotNull
        Long customerId;
}