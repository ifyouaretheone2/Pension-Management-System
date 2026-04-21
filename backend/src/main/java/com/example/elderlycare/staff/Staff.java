package com.example.elderlycare.staff;

public class Staff {
  private Long id;
  private String name;
  private String role;
  private String phone;
  private Boolean onDuty;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getRole() {
    return role;
  }

  public void setRole(String role) {
    this.role = role;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }

  public Boolean getOnDuty() {
    return onDuty;
  }

  public void setOnDuty(Boolean onDuty) {
    this.onDuty = onDuty;
  }
}

