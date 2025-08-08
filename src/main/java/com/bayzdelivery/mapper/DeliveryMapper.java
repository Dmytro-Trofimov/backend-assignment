package com.bayzdelivery.mapper;

import com.bayzdelivery.model.dto.request.DeliveryCreateRequest;
import com.bayzdelivery.model.dto.response.DeliveryResponse;
import com.bayzdelivery.model.entity.Delivery;
import com.bayzdelivery.model.entity.Person;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DeliveryMapper {

    @Mapping(target = "deliveryMan", expression = "java(toPerson(entity.getDeliveryManId()))")
    @Mapping(target = "customer", expression = "java(toPerson(entity.getCustomerId()))")
    Delivery toEntity(DeliveryCreateRequest entity);

    @Mapping(target = "deliveryManId", source = "deliveryMan.id")
    @Mapping(target = "customerId", source = "customer.id")
    DeliveryResponse toDeliveryResponse(Delivery entity);

    default Person toPerson(Long id) {
        if (id == null) {
            return null;
        }
        Person person = new Person();
        person.setId(id);
        return person;
    }
}



