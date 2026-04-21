package com.example.elderlycare.activity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public record ActivityUpsertRequest(
    @NotBlank @Size(max = 80) String title,
    @NotBlank @Size(max = 80) String location,
    @NotNull LocalDateTime startTime,
    @NotNull LocalDateTime endTime,
    Long organizerStaffId,
    @NotNull List<Long> participantResidentIds) {}

