package com.example.elderlycare.careexecution;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/care-executions")
public class CareExecutionController {
  private final CareExecutionService service;

  public CareExecutionController(CareExecutionService service) {
    this.service = service;
  }

  @GetMapping
  public List<CareExecution> list(
      @RequestParam(required = false) Long residentId,
      @RequestParam(required = false) Long staffId,
      @RequestParam(required = false) Long carePlanId,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    if (residentId != null) {
      if (date != null) {
        return service.listByResidentIdAndDate(residentId, date);
      }
      return service.listByResidentId(residentId);
    }
    if (staffId != null) {
      return service.listByStaffId(staffId);
    }
    if (carePlanId != null) {
      return service.listByCarePlanId(carePlanId);
    }
    return service.list();
  }

  @GetMapping("/{id}")
  public CareExecution get(@PathVariable long id) {
    return service.get(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CareExecution create(@Valid @RequestBody CareExecutionUpsertRequest req) {
    return service.create(req);
  }

  @PostMapping("/generate-daily")
  @ResponseStatus(HttpStatus.CREATED)
  public List<CareExecution> generateDailyTasks(
      @RequestParam(required = false) Long residentId,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    LocalDate targetDate = date != null ? date : LocalDate.now();
    if (residentId != null) {
      return service.generateDailyTasksForResident(residentId, targetDate);
    }
    return service.generateDailyTasksForAllResidents(targetDate);
  }

  @PostMapping("/{id}/execute")
  public CareExecution execute(
      @PathVariable long id,
      @RequestParam long staffId,
      @RequestParam(required = false) String notes,
      @RequestParam(required = false) Integer systolic,
      @RequestParam(required = false) Integer diastolic,
      @RequestParam(required = false) String medicationDetails,
      @RequestParam(required = false) String rehabDetails) {
    return service.execute(id, staffId, notes, systolic, diastolic, medicationDetails, rehabDetails);
  }

  @PostMapping("/{id}/skip")
  public CareExecution skip(
      @PathVariable long id,
      @RequestParam long staffId,
      @RequestParam(required = false) String reason) {
    return service.skip(id, staffId, reason);
  }

  @PutMapping("/{id}")
  public CareExecution update(
      @PathVariable long id, @Valid @RequestBody CareExecutionUpsertRequest req) {
    return service.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable long id) {
    service.delete(id);
  }
}
