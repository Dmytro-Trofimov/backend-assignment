package com.bayzdelivery.service;

import com.bayzdelivery.exceptions.NotFoundException;
import com.bayzdelivery.model.entity.Person;
import com.bayzdelivery.model.enums.Role;
import com.bayzdelivery.repositories.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonServiceImplTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonServiceImpl personService;

    private Person testPerson;
    private Person existingPerson;

    @BeforeEach
    void setUp() {
        testPerson = Person.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@example.com")
                .registrationNumber("12345")
                .role(Role.CUSTOMER)
                .build();

        existingPerson = Person.builder()
                .id(2L)
                .name("Jane Smith")
                .email("jane.smith@example.com")
                .registrationNumber("67890")
                .role(Role.DELIVERY_MAN)
                .build();
    }

    @Test
    void getAll_shouldReturnListOfPersons() {
        when(personRepository.findAll()).thenReturn(List.of(testPerson, existingPerson));

        List<Person> result = personService.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(personRepository, times(1)).findAll();
    }

    @Test
    void getAll_whenNoPersonsExist_shouldReturnEmptyList() {
        when(personRepository.findAll()).thenReturn(List.of());

        List<Person> result = personService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(personRepository, times(1)).findAll();
    }

    @Test
    void save_withValidPerson_shouldReturnSavedPerson() {
        when(personRepository.existsByEmail(testPerson.getEmail())).thenReturn(false);
        when(personRepository.save(testPerson)).thenReturn(testPerson);

        Person result = personService.save(testPerson);

        assertNotNull(result);
        assertEquals(testPerson.getId(), result.getId());
        assertEquals(testPerson.getEmail(), result.getEmail());
        verify(personRepository, times(1)).existsByEmail(testPerson.getEmail());
        verify(personRepository, times(1)).save(testPerson);
    }

    @Test
    void save_whenEmailIsNull_shouldThrowIllegalArgumentException() {
        testPerson.setEmail(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> personService.save(testPerson));
        assertEquals("Email is required", exception.getMessage());
        verify(personRepository, never()).existsByEmail(anyString());
        verify(personRepository, never()).save(any());
    }

    @Test
    void save_whenEmailAlreadyExistsForNewPerson_shouldThrowIllegalStateException() {
        testPerson.setId(null);
        when(personRepository.existsByEmail(testPerson.getEmail())).thenReturn(true);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> personService.save(testPerson));
        assertEquals("User with this email already exists", exception.getMessage());
        verify(personRepository, times(1)).existsByEmail(testPerson.getEmail());
        verify(personRepository, never()).save(any());
    }

    @Test
    void save_whenEmailExistsButForSamePerson_shouldUpdatePerson() {
        when(personRepository.existsByEmail(testPerson.getEmail())).thenReturn(true);
        when(personRepository.save(testPerson)).thenReturn(testPerson);

        Person result = personService.save(testPerson);

        assertNotNull(result);
        assertEquals(testPerson.getId(), result.getId());
        verify(personRepository, times(1)).existsByEmail(testPerson.getEmail());
        verify(personRepository, times(1)).save(testPerson);
    }

    @Test
    void findById_withExistingId_shouldReturnPerson() {
        when(personRepository.findById(testPerson.getId())).thenReturn(Optional.of(testPerson));

        Person result = personService.findById(testPerson.getId());

        assertNotNull(result);
        assertEquals(testPerson.getId(), result.getId());
        verify(personRepository, times(1)).findById(testPerson.getId());
    }

    @Test
    void findById_withNonExistingId_shouldReturnNull() {
        Long nonExistingId = 999L;
        when(personRepository.findById(nonExistingId)).thenReturn(Optional.empty());


        assertThrows(NotFoundException.class, () -> personService.findById(nonExistingId));
        verify(personRepository, times(1)).findById(nonExistingId);
    }

}