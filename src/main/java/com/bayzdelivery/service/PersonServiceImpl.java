package com.bayzdelivery.service;

import com.bayzdelivery.exceptions.BadRequestException;
import com.bayzdelivery.exceptions.NotFoundException;
import com.bayzdelivery.model.entity.Person;
import com.bayzdelivery.repositories.PersonRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;

    @Override
    public List<Person> getAll() {
        return personRepository.findAll();
    }

    @Override
    @Transactional
    public Person save(Person person) {
        if (person.getEmail() == null) throw new IllegalArgumentException("Email is required");
        boolean exists = personRepository.existsByEmail(person.getEmail());
        if (exists && person.getId() == null) {
            throw new IllegalStateException("User with this email already exists");
        } else if (person.getRole() == null) {
            throw new BadRequestException("Role is required");
        }
        return personRepository.save(person);
    }

    @Override
    public Person findById(Long personId) {
        return personRepository.findById(personId).orElseThrow(() -> new NotFoundException("Person not found by id: " + personId));
    }
}
