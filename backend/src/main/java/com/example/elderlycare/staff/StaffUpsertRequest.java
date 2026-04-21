package com.example.elderlycare.staff;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StaffUpsertRequest(
    @NotBlank @Size(max = 50) String name,
    @NotBlank @Size(max = 30) String role,
    @NotBlank @Size(max = 30) String phone,
    @NotNull Boolean onDuty) {}

