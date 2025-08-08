package com.bayzdelivery.mapper;

import com.bayzdelivery.model.dto.request.PersonCreateRequest;
import com.bayzdelivery.model.dto.response.PersonResponse;
import com.bayzdelivery.model.entity.Person;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PersonMapper {
    PersonResponse toPersonResponse(Person person);
    Person toEntity(PersonCreateRequest personCreateRequest);
}
