package com.bayzdelivery.model.dto.response;

import com.bayzdelivery.model.enums.Role;

public record PersonResponse(
        Long id,
        String name,
        String email,
        String registrationNumber,
        Role role
) {}
