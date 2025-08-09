package com.bayzdelivery.controller;

import com.bayzdelivery.mapper.DeliveryMapper;
import com.bayzdelivery.model.dto.TopDeliveryManDTO;
import com.bayzdelivery.model.dto.request.DeliveryCreateRequest;
import com.bayzdelivery.model.dto.response.DeliveryResponse;
import com.bayzdelivery.model.entity.Delivery;
import com.bayzdelivery.service.DeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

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

    @GetMapping("/top")
    public ResponseEntity<List<TopDeliveryManDTO>> getTopDeliveryMen(@RequestParam Instant start,
                                                                     @RequestParam Instant end) {
        return ResponseEntity.ok(deliveryService.getTopDeliveryMen(start, end));
    }
}
