package com.bayzdelivery.controller;

import java.util.List;

import com.bayzdelivery.mapper.PersonMapper;
import com.bayzdelivery.model.dto.request.PersonCreateRequest;
import com.bayzdelivery.model.dto.response.PersonResponse;
import com.bayzdelivery.model.entity.Person;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.bayzdelivery.service.PersonService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/person")
public class PersonController {

    private final PersonService personService;
    private final PersonMapper personMapper;

    @GetMapping
    public ResponseEntity<List<Person>> getAllPersons() {
        return ResponseEntity.ok(personService.getAll());
    }

    @PostMapping
    public ResponseEntity<PersonResponse> createPerson(@Valid @RequestBody PersonCreateRequest request) {
        return ResponseEntity.ok(personMapper.toPersonResponse(
                personService.save(personMapper.toEntity(request))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonResponse> getPerson(@PathVariable Long id) {
        return ResponseEntity.ok(personMapper.toPersonResponse(personService.findById(id)));
    }
}
