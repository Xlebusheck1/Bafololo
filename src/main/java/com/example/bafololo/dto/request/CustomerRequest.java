package com.example.bafololo.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CustomerRequest(
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "\\+?[0-9]{7,15}") String phone,
        @NotBlank @Email String email
) {
}
