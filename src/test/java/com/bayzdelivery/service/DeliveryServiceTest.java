package com.bayzdelivery.service;

import com.bayzdelivery.exceptions.BadRequestException;
import com.bayzdelivery.exceptions.NotFoundException;
import com.bayzdelivery.model.dto.TopDeliveryManDTO;
import com.bayzdelivery.model.entity.Delivery;
import com.bayzdelivery.model.entity.Person;
import com.bayzdelivery.repositories.DeliveryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeliveryServiceTest {

    @Mock
    private DeliveryRepository deliveryRepository;

    @InjectMocks
    private DeliveryServiceImpl deliveryService;

    @Test
    void save_shouldThrowExceptionWhenDeliveryManIsNull() {
        Delivery delivery = new Delivery();
        delivery.setDeliveryMan(null);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> deliveryService.save(delivery));

        assertEquals("Delivery must have a deliveryMan with id", exception.getMessage());
    }

    @Test
    void save_shouldThrowExceptionWhenDeliveryManIdIsNull() {
        Delivery delivery = new Delivery();
        Person deliveryMan = new Person();
        delivery.setDeliveryMan(deliveryMan);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> deliveryService.save(delivery));

        assertEquals("Delivery must have a deliveryMan with id", exception.getMessage());
    }

    @Test
    void save_shouldThrowExceptionWhenStartTimeNotBeforeEndTime() {
        Delivery delivery = new Delivery();
        Person deliveryMan = new Person();
        deliveryMan.setId(1L);
        delivery.setDeliveryMan(deliveryMan);
        delivery.setStartTime(Instant.now());
        delivery.setEndTime(Instant.now().minusSeconds(60));

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> deliveryService.save(delivery));

        assertEquals("Start time must be before end time", exception.getMessage());
    }

    @Test
    void save_shouldThrowExceptionWhenDeliveryManHasActiveDelivery() {
        Delivery delivery = new Delivery();
        Person deliveryMan = new Person();
        deliveryMan.setId(1L);
        delivery.setDeliveryMan(deliveryMan);
        delivery.setStartTime(Instant.now());

        when(deliveryRepository.existsByDeliveryManIdAndEndTimeIsNull(1L)).thenReturn(true);

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> deliveryService.save(delivery));

        assertEquals("Delivery man already has an active delivery", exception.getMessage());
        verify(deliveryRepository).existsByDeliveryManIdAndEndTimeIsNull(1L);
    }

    @Test
    void save_shouldCalculateCommissionCorrectly() {
        Delivery delivery = new Delivery();
        Person deliveryMan = new Person();
        deliveryMan.setId(1L);
        delivery.setDeliveryMan(deliveryMan);
        delivery.setStartTime(Instant.now());
        delivery.setPrice(100.0);
        delivery.setDistance(10.0);

        when(deliveryRepository.existsByDeliveryManIdAndEndTimeIsNull(1L)).thenReturn(false);
        when(deliveryRepository.save(any(Delivery.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Delivery savedDelivery = deliveryService.save(delivery);

        assertNotNull(savedDelivery.getCommission());
        assertEquals(100 * 0.05 + 10 * 0.5, savedDelivery.getCommission());
        verify(deliveryRepository).save(delivery);
    }

    @Test
    void save_shouldHandleNullPriceAndDistance() {
        Delivery delivery = new Delivery();
        Person deliveryMan = new Person();
        deliveryMan.setId(1L);
        delivery.setDeliveryMan(deliveryMan);
        delivery.setStartTime(Instant.now());
        delivery.setPrice(null);
        delivery.setDistance(null);

        when(deliveryRepository.existsByDeliveryManIdAndEndTimeIsNull(1L)).thenReturn(false);
        when(deliveryRepository.save(any(Delivery.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Delivery savedDelivery = deliveryService.save(delivery);

        assertEquals(0.0 * 0.05 + 0.0 * 0.5, savedDelivery.getCommission());
    }

    @Test
    void findById_shouldReturnDeliveryWhenExists() {
        Long deliveryId = 1L;
        Delivery expectedDelivery = new Delivery();
        expectedDelivery.setId(deliveryId);

        when(deliveryRepository.findById(deliveryId)).thenReturn(Optional.of(expectedDelivery));

        Delivery actualDelivery = deliveryService.findById(deliveryId);

        assertEquals(expectedDelivery, actualDelivery);
        verify(deliveryRepository).findById(deliveryId);
    }

    @Test
    void findById_shouldThrowExceptionWhenDeliveryNotFound() {
        Long deliveryId = 1L;

        when(deliveryRepository.findById(deliveryId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> deliveryService.findById(deliveryId));

        assertEquals("Delivery not found with id: " + deliveryId, exception.getMessage());
        verify(deliveryRepository).findById(deliveryId);
    }

    @Test
    void getTopDeliveryMen_shouldThrowExceptionWhenStartIsNull() {
        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> deliveryService.getTopDeliveryMen(null, Instant.now()));

        assertEquals("Start and end times are required", exception.getMessage());
    }

    @Test
    void getTopDeliveryMen_shouldThrowExceptionWhenEndIsNull() {
        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> deliveryService.getTopDeliveryMen(Instant.now(), null));

        assertEquals("Start and end times are required", exception.getMessage());
    }

    @Test
    void getTopDeliveryMen_shouldThrowExceptionWhenStartNotBeforeEnd() {
        Instant now = Instant.now();
        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> deliveryService.getTopDeliveryMen(now, now.minusSeconds(60)));

        assertEquals("Start time must be before end time", exception.getMessage());
    }

    @Test
    void getTopDeliveryMen_shouldReturnEmptyListWhenRepositoryReturnsNull() {
        Instant start = Instant.now().minusSeconds(3600);
        Instant end = Instant.now();

        when(deliveryRepository.findTopDeliveryMenBetween(start, end)).thenReturn(null);

        List<TopDeliveryManDTO> result = deliveryService.getTopDeliveryMen(start, end);

        assertTrue(result.isEmpty());
        verify(deliveryRepository).findTopDeliveryMenBetween(start, end);
    }

    @Test
    void getTopDeliveryMen_shouldReturnLimitedList() {
        Instant start = Instant.now().minusSeconds(3600);
        Instant end = Instant.now();

        List<TopDeliveryManDTO> mockList = List.of(
                new TopDeliveryManDTO(1L, "John", 50.0, 10.0, 1L),
                new TopDeliveryManDTO(2L, "Mike", 45.0, 8.0, 8L),
                new TopDeliveryManDTO(3L, "Steve", 40.0, 7.0, 0L),
                new TopDeliveryManDTO(4L, "Dave", 35.0, 6.0, 6L)
        );

        when(deliveryRepository.findTopDeliveryMenBetween(start, end)).thenReturn(mockList);

        List<TopDeliveryManDTO> result = deliveryService.getTopDeliveryMen(start, end);

        assertEquals(3, result.size());
        assertEquals(1L, result.get(0).id());
        assertEquals(2L, result.get(1).id());
        assertEquals(3L, result.get(2).id());
        verify(deliveryRepository).findTopDeliveryMenBetween(start, end);
    }
}
