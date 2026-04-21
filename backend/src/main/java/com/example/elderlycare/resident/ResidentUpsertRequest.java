package com.example.elderlycare.resident;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ResidentUpsertRequest(
    @NotBlank @Size(max = 50) String name,
    @NotBlank @Size(max = 10) String gender,
    @NotNull @Min(0) @Max(150) Integer age,
    @NotBlank @Size(max = 20) String roomNo,
    @NotBlank @Size(max = 50) String contactName,
    @NotBlank @Size(max = 30) String contactPhone,
    @Size(max = 200) String healthNotes,
    @NotNull LocalDate checkInDate) {}

