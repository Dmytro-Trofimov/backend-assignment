package com.bayzdelivery.controller;

import com.bayzdelivery.mapper.PersonMapper;
import com.bayzdelivery.model.dto.request.PersonCreateRequest;
import com.bayzdelivery.model.dto.response.PersonResponse;
import com.bayzdelivery.model.entity.Person;
import com.bayzdelivery.model.enums.Role;
import com.bayzdelivery.service.PersonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PersonControllerTest {

  @Mock
  private PersonService personService;

  @Mock
  private PersonMapper personMapper;

  @InjectMocks
  private PersonController personController;

  private MockMvc mockMvc;
  private ObjectMapper objectMapper = new ObjectMapper();

  private final Person testPerson = Person.builder()
          .id(1L)
          .name("Test User")
          .email("test@example.com")
          .registrationNumber("12345")
          .role(Role.CUSTOMER)
          .build();

  private final PersonResponse testResponse = new PersonResponse(
          1L, "Test User", "test@example.com", "12345", Role.CUSTOMER
  );

  private final PersonCreateRequest testRequest = new PersonCreateRequest(
          "Test User", "test@example.com", "12345", Role.CUSTOMER
  );

  @Test
  void createPerson_WithValidRequest_ShouldReturnCreatedPerson() throws Exception {
    mockMvc = MockMvcBuilders.standaloneSetup(personController).build();
    when(personMapper.toEntity(testRequest)).thenReturn(testPerson);
    when(personService.save(testPerson)).thenReturn(testPerson);
    when(personMapper.toPersonResponse(testPerson)).thenReturn(testResponse);

    mockMvc.perform(post("/person")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(testRequest)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.name").value("Test User"))
            .andExpect(jsonPath("$.email").value("test@example.com"));
  }

  @Test
  void createPerson_WithInvalidRequest_ShouldReturnBadRequest() throws Exception {
    mockMvc = MockMvcBuilders.standaloneSetup(personController).build();
    PersonCreateRequest invalidRequest = new PersonCreateRequest(
            "", "invalid-email", "", null
    );

    mockMvc.perform(post("/person")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)))
            .andExpect(status().isBadRequest());
  }

  @Test
  void getPerson_WithExistingId_ShouldReturnPerson() throws Exception {
    mockMvc = MockMvcBuilders.standaloneSetup(personController).build();
    when(personService.findById(1L)).thenReturn(testPerson);
    when(personMapper.toPersonResponse(testPerson)).thenReturn(testResponse);

    mockMvc.perform(get("/person/1")
                    .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.name").value("Test User"));
  }

  @Test
  void getPerson_WithNonExistingId_ShouldReturnOkWithNull() throws Exception {
    mockMvc = MockMvcBuilders.standaloneSetup(personController).build();
    when(personService.findById(999L)).thenReturn(null);

    mockMvc.perform(get("/person/999")
                    .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk());
  }
}
