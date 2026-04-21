package com.example.elderlycare.careexecution;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class CareExecution {
  private Long id;
  private Long carePlanId;
  private Long residentId;
  private Long staffId;
  private LocalDate scheduledDate;
  private LocalDateTime executedAt;
  private ExecutionStatus status;
  private String notes;
  private Integer systolic;
  private Integer diastolic;
  private String medicationDetails;
  private String rehabDetails;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getCarePlanId() {
    return carePlanId;
  }

  public void setCarePlanId(Long carePlanId) {
    this.carePlanId = carePlanId;
  }

  public Long getResidentId() {
    return residentId;
  }

  public void setResidentId(Long residentId) {
    this.residentId = residentId;
  }

  public Long getStaffId() {
    return staffId;
  }

  public void setStaffId(Long staffId) {
    this.staffId = staffId;
  }

  public LocalDate getScheduledDate() {
    return scheduledDate;
  }

  public void setScheduledDate(LocalDate scheduledDate) {
    this.scheduledDate = scheduledDate;
  }

  public LocalDateTime getExecutedAt() {
    return executedAt;
  }

  public void setExecutedAt(LocalDateTime executedAt) {
    this.executedAt = executedAt;
  }

  public ExecutionStatus getStatus() {
    return status;
  }

  public void setStatus(ExecutionStatus status) {
    this.status = status;
  }

  public String getNotes() {
    return notes;
  }

  public void setNotes(String notes) {
    this.notes = notes;
  }

  public Integer getSystolic() {
    return systolic;
  }

  public void setSystolic(Integer systolic) {
    this.systolic = systolic;
  }

  public Integer getDiastolic() {
    return diastolic;
  }

  public void setDiastolic(Integer diastolic) {
    this.diastolic = diastolic;
  }

  public String getMedicationDetails() {
    return medicationDetails;
  }

  public void setMedicationDetails(String medicationDetails) {
    this.medicationDetails = medicationDetails;
  }

  public String getRehabDetails() {
    return rehabDetails;
  }

  public void setRehabDetails(String rehabDetails) {
    this.rehabDetails = rehabDetails;
  }
}
