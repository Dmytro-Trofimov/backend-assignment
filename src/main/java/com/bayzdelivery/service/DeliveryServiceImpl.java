package com.bayzdelivery.service;

import com.bayzdelivery.exceptions.BadRequestException;
import com.bayzdelivery.exceptions.NotFoundException;
import com.bayzdelivery.model.dto.TopDeliveryManDTO;
import com.bayzdelivery.model.entity.Delivery;
import com.bayzdelivery.repositories.DeliveryRepository;
import com.bayzdelivery.repositories.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final PersonRepository personRepository;

    @Override
    @Transactional
    public Delivery save(Delivery delivery) {

        if (delivery.getDeliveryMan() == null || delivery.getDeliveryMan().getId() == null) {
            throw new BadRequestException("Delivery must have a deliveryMan with id");
        }
        if (delivery.getStartTime() != null && delivery.getEndTime() != null
                && !delivery.getStartTime().isBefore(delivery.getEndTime())) {
            throw new BadRequestException("Start time must be before end time");
        }

        Long deliveryManId = delivery.getDeliveryMan().getId();

        if (deliveryRepository.existsByDeliveryManIdAndEndTimeIsNull(deliveryManId)) {
            throw new BadRequestException("Delivery man already has an active delivery");
        }

        delivery.setCommission(calculateCommission(delivery.getPrice(), delivery.getDistance()));
        return deliveryRepository.save(delivery);
    }


    private double calculateCommission(Double price, Double distance) {
        double p = price == null ? 0.0 : price;
        double d = distance == null ? 0.0 : distance;
        return p * 0.05 + d * 0.5;
    }


    @Override
    public Delivery findById(Long deliveryId) {
        return deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new NotFoundException("Delivery not found with id: " + deliveryId));
    }

    @Override
    public List<TopDeliveryManDTO> getTopDeliveryMen(Instant start, Instant end) {
        if (start == null || end == null) {
            throw new BadRequestException("Start and end times are required");
        }
        if (!start.isBefore(end)) {
            throw new BadRequestException("Start time must be before end time");
        }
        List<TopDeliveryManDTO> all = deliveryRepository.findTopDeliveryMenBetween(start, end);
        return all == null ? List.of() : all.stream().limit(3).toList();
    }

}
