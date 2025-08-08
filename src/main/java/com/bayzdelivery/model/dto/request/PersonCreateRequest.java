package com.bayzdelivery.model.dto.request;

import com.bayzdelivery.model.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PersonCreateRequest(
        @NotBlank String name,
        @NotNull @Email String email,
        String registrationNumber,
        @NotNull Role role
) {}

