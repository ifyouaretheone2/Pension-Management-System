package com.example.elderlycare.careplan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public record CarePlanUpsertRequest(
    @NotNull Long residentId,
    @NotNull CareTaskType taskType,
    @NotBlank @Size(max = 100) String taskName,
    @Size(max = 200) String description,
    @NotNull FrequencyType frequency,
    List<DayOfWeek> scheduledDays,
    @NotNull LocalTime scheduledTime,
    @NotNull Boolean active) {}
