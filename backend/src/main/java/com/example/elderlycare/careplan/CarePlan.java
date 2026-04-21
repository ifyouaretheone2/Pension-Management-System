package com.example.elderlycare.careplan;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public class CarePlan {
  private Long id;
  private Long residentId;
  private CareTaskType taskType;
  private String taskName;
  private String description;
  private FrequencyType frequency;
  private List<DayOfWeek> scheduledDays;
  private LocalTime scheduledTime;
  private Boolean active;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getResidentId() {
    return residentId;
  }

  public void setResidentId(Long residentId) {
    this.residentId = residentId;
  }

  public CareTaskType getTaskType() {
    return taskType;
  }

  public void setTaskType(CareTaskType taskType) {
    this.taskType = taskType;
  }

  public String getTaskName() {
    return taskName;
  }

  public void setTaskName(String taskName) {
    this.taskName = taskName;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public FrequencyType getFrequency() {
    return frequency;
  }

  public void setFrequency(FrequencyType frequency) {
    this.frequency = frequency;
  }

  public List<DayOfWeek> getScheduledDays() {
    return scheduledDays;
  }

  public void setScheduledDays(List<DayOfWeek> scheduledDays) {
    this.scheduledDays = scheduledDays;
  }

  public LocalTime getScheduledTime() {
    return scheduledTime;
  }

  public void setScheduledTime(LocalTime scheduledTime) {
    this.scheduledTime = scheduledTime;
  }

  public Boolean getActive() {
    return active;
  }

  public void setActive(Boolean active) {
    this.active = active;
  }
}
