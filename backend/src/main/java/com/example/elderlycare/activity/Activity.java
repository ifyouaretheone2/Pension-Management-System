package com.example.elderlycare.activity;

import java.time.LocalDateTime;
import java.util.List;

public class Activity {
  private Long id;
  private String title;
  private String location;
  private LocalDateTime startTime;
  private LocalDateTime endTime;
  private Long organizerStaffId;
  private List<Long> participantResidentIds;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getLocation() {
    return location;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public LocalDateTime getStartTime() {
    return startTime;
  }

  public void setStartTime(LocalDateTime startTime) {
    this.startTime = startTime;
  }

  public LocalDateTime getEndTime() {
    return endTime;
  }

  public void setEndTime(LocalDateTime endTime) {
    this.endTime = endTime;
  }

  public Long getOrganizerStaffId() {
    return organizerStaffId;
  }

  public void setOrganizerStaffId(Long organizerStaffId) {
    this.organizerStaffId = organizerStaffId;
  }

  public List<Long> getParticipantResidentIds() {
    return participantResidentIds;
  }

  public void setParticipantResidentIds(List<Long> participantResidentIds) {
    this.participantResidentIds = participantResidentIds;
  }
}

