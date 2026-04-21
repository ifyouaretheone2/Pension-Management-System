package com.example.elderlycare.careexecution;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CareExecutionUpsertRequest(
    @NotNull Long carePlanId,
    @NotNull Long residentId,
    Long staffId,
    @NotNull LocalDate scheduledDate,
    LocalDateTime executedAt,
    ExecutionStatus status,
    @Size(max = 200) String notes,
    @Min(60) @Max(250) Integer systolic,
    @Min(40) @Max(150) Integer diastolic,
    @Size(max = 200) String medicationDetails,
    @Size(max = 200) String rehabDetails) {}
