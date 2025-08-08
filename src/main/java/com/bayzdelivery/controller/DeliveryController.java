package com.bayzdelivery.controller;

import com.bayzdelivery.model.Delivery;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.bayzdelivery.service.DeliveryService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/delivery")
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping
    public ResponseEntity<Delivery> createNewDelivery(@RequestBody Delivery delivery) {
        return ResponseEntity.ok(deliveryService.save(delivery));
    }

    @GetMapping(path = "/{id}")
    public ResponseEntity<Delivery> getDeliveryById(@PathVariable(name="id",required=true)Long deliveryId){
        Delivery delivery = deliveryService.findById(deliveryId);
        if (delivery !=null)
            return ResponseEntity.ok(delivery);
        return ResponseEntity.notFound().build();
    }
}
