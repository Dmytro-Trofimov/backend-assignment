package com.bayzdelivery.service;

import com.bayzdelivery.model.dto.TopDeliveryManDTO;
import com.bayzdelivery.model.entity.Delivery;
import com.bayzdelivery.model.entity.Person;
import com.bayzdelivery.model.enums.Role;
import com.bayzdelivery.repositories.DeliveryRepository;
import com.bayzdelivery.repositories.PersonRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@Transactional
class DeliveryServiceIntegrationTest {

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private PersonRepository personRepository;

    @Test
    void save_shouldPersistDeliveryWithCommission() {
        Person deliveryMan = new Person(1L, "John", "john@mail.com", "123", Role.DELIVERY_MAN);
        deliveryMan.setName("Test Delivery Man");
        deliveryMan = personRepository.save(deliveryMan);

        Delivery delivery = new Delivery();
        delivery.setDeliveryMan(deliveryMan);
        delivery.setStartTime(Instant.now());
        delivery.setPrice(100.0);
        delivery.setDistance(10.0);

        Delivery savedDelivery = deliveryService.save(delivery);

        assertNotNull(savedDelivery.getId());
        assertEquals(100 * 0.05 + 10 * 0.5, savedDelivery.getCommission());

        Delivery foundDelivery = deliveryRepository.findById(savedDelivery.getId()).orElseThrow();
        assertEquals(savedDelivery.getCommission(), foundDelivery.getCommission());
    }

    @Test
    @Transactional
    void getTopDeliveryMen_shouldReturnCorrectResults() {
        Person deliveryMan1 = personRepository.save(
                Person.builder()
                        .name("John")
                        .email("john@mail.com")
                        .role(Role.DELIVERY_MAN)
                        .build()
        );

        Person deliveryMan2 = personRepository.save(
                Person.builder()
                        .name("Mike")
                        .email("mike@mail.com")
                        .role(Role.DELIVERY_MAN)
                        .build()
        );

        Person customer = personRepository.save(
                Person.builder()
                        .name("Customer")
                        .email("customer@mail.com")
                        .role(Role.CUSTOMER)
                        .build()
        );

        Instant now = Instant.now();
        Instant oneHourAgo = now.minusSeconds(3600);
        Instant twoHoursAgo = now.minusSeconds(7200);

        Delivery delivery1 = Delivery.builder()
                .startTime(twoHoursAgo)
                .endTime(oneHourAgo)
                .price(100.0)
                .distance(10.0)
                .deliveryMan(deliveryMan1)
                .customer(customer)
                .build();

        Delivery delivery2 = Delivery.builder()
                .startTime(oneHourAgo)
                .endTime(now)
                .price(200.0)
                .distance(20.0)
                .deliveryMan(deliveryMan1)
                .customer(customer)
                .build();

        Delivery delivery3 = Delivery.builder()
                .startTime(twoHoursAgo)
                .endTime(oneHourAgo)
                .price(300.0)
                .distance(10.0)
                .deliveryMan(deliveryMan2)
                .customer(customer)
                .build();

        Delivery delivery4 = Delivery.builder()
                .startTime(oneHourAgo)
                .endTime(now)
                .price(300.0)
                .distance(20.0)
                .deliveryMan(deliveryMan2)
                .customer(customer)
                .build();

        delivery1 = deliveryService.save(delivery1);
        delivery2 = deliveryService.save(delivery2);
        delivery3 = deliveryService.save(delivery3);
        delivery4 = deliveryService.save(delivery4);

        double commission1 = 100 * 0.05 + 10 * 0.5;
        double commission2 = 200 * 0.05 + 20 * 0.5;
        double commission3 = 300 * 0.05 + 10 * 0.5;
        double commission4 = 300 * 0.05 + 20 * 0.5;

        double avgJohn = (commission1 + commission2) / 2;
        double avgMike = (commission3 + commission4) / 2;

        List<TopDeliveryManDTO> topDeliveryMen = deliveryService.getTopDeliveryMen(twoHoursAgo, now);

        assertEquals(2, topDeliveryMen.size());

        assertEquals("Mike", topDeliveryMen.get(0).name());
        assertEquals(22.5, topDeliveryMen.get(0).averageCommission());
        assertEquals("John", topDeliveryMen.get(1).name());
        assertEquals(15.0, topDeliveryMen.get(1).averageCommission());
    }
}