package com.bayzdelivery.controller;

import com.bayzdelivery.exceptions.BadRequestException;
import com.bayzdelivery.exceptions.NotFoundException;
import com.bayzdelivery.mapper.DeliveryMapper;
import com.bayzdelivery.model.dto.TopDeliveryManDTO;
import com.bayzdelivery.model.dto.request.DeliveryCreateRequest;
import com.bayzdelivery.model.dto.response.DeliveryResponse;
import com.bayzdelivery.model.entity.Delivery;
import com.bayzdelivery.service.DeliveryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.List;

@WebMvcTest(DeliveryController.class)
class DeliveryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private DeliveryService deliveryService;

    @MockBean
    private DeliveryMapper deliveryMapper;

    @Test
    void createDelivery_ValidRequest_ReturnsCreatedDelivery() throws Exception {
        DeliveryCreateRequest request = new DeliveryCreateRequest();
        request.setStartTime(Instant.now());
        request.setPrice(100.0);
        request.setDistance(10.0);
        request.setDeliveryManId(1L);
        request.setCustomerId(2L);

        Delivery delivery = new Delivery();
        delivery.setId(1L);
        delivery.setPrice(request.getPrice());
        delivery.setDistance(request.getDistance());

        Mockito.when(deliveryMapper.toEntity(request)).thenReturn(delivery);
        Mockito.when(deliveryService.save(delivery)).thenReturn(delivery);

        mockMvc.perform(post("/delivery")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void createDelivery_InvalidRequest_ReturnsBadRequest() throws Exception {
        DeliveryCreateRequest invalidRequest = new DeliveryCreateRequest();
        invalidRequest.setPrice(-100.0);

        mockMvc.perform(post("/delivery")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getDelivery_ExistingId_ReturnsDelivery() throws Exception {
        Long deliveryId = 1L;
        Delivery delivery = new Delivery();
        delivery.setId(deliveryId);
        delivery.setPrice(100.0);

        DeliveryResponse response = new DeliveryResponse(
                deliveryId, Instant.now(), null, 10.0, 100.0, 10.0,
                1L, 2L);

        Mockito.when(deliveryService.findById(deliveryId)).thenReturn(delivery);
        Mockito.when(deliveryMapper.toDeliveryResponse(delivery)).thenReturn(response);

        mockMvc.perform(get("/delivery/{id}", deliveryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(deliveryId.intValue())))
                .andExpect(jsonPath("$.price", is(100.0)));
    }

    @Test
    void getDelivery_NonExistingId_ReturnsNotFound() throws Exception {
        Long nonExistingId = 999L;
        Mockito.when(deliveryService.findById(nonExistingId))
                .thenThrow(new NotFoundException("Delivery not found"));

        mockMvc.perform(get("/delivery/{id}", nonExistingId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getTopDeliveryMen_ValidPeriod_ReturnsTop3() throws Exception {
        Instant start = Instant.parse("2025-01-01T00:00:00Z");
        Instant end = Instant.parse("2025-01-31T23:59:59Z");

        List<TopDeliveryManDTO> topDeliveryMen = List.of(
                new TopDeliveryManDTO(1L, "John", 50.0, 10.0, 10L),
                new TopDeliveryManDTO(2L, "Mike", 45.0, 8.0, 8L),
                new TopDeliveryManDTO(3L, "Anna", 40.0, 7.0, 7L)
        );

        Mockito.when(deliveryService.getTopDeliveryMen(start, end)).thenReturn(topDeliveryMen);

        mockMvc.perform(get("/delivery/top")
                        .param("start", start.toString())
                        .param("end", end.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].name", is("John")))
                .andExpect(jsonPath("$[0].averageCommission", is(10.0)))
                .andExpect(jsonPath("$[2].name", is("Anna")));
    }

    @Test
    void getTopDeliveryMen_InvalidPeriod_ReturnsBadRequest() throws Exception {
        Instant start = Instant.parse("2025-01-31T00:00:00Z");
        Instant end = Instant.parse("2025-01-01T23:59:59Z");

        Mockito.when(deliveryService.getTopDeliveryMen(start, end))
                .thenThrow(new BadRequestException("Start time must be before end time"));

        mockMvc.perform(get("/delivery/top")
                        .param("start", start.toString())
                        .param("end", end.toString()))
                .andExpect(status().isBadRequest());
    }
}
