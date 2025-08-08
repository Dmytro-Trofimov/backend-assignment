package com.bayzdelivery.controller;

import com.bayzdelivery.mapper.DeliveryMapper;
import com.bayzdelivery.model.dto.request.DeliveryCreateRequest;
import com.bayzdelivery.model.dto.response.DeliveryResponse;
import com.bayzdelivery.model.entity.Delivery;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.bayzdelivery.service.DeliveryService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;
    private final DeliveryMapper deliveryMapper;

    @PostMapping
    public ResponseEntity<DeliveryResponse> createDelivery(
            @Valid @RequestBody DeliveryCreateRequest delivery) {
        Delivery entity = deliveryMapper.toEntity(delivery);
        Delivery saved = deliveryService.save(entity);
        return ResponseEntity.ok(deliveryMapper.toDeliveryResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeliveryResponse> getDelivery(@PathVariable Long id) {
        return ResponseEntity.ok(deliveryMapper.toDeliveryResponse(deliveryService.findById(id)));
    }
}
