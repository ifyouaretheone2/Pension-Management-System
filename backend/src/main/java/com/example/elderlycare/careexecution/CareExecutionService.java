package com.example.elderlycare.careexecution;

import com.example.elderlycare.careplan.CarePlan;
import com.example.elderlycare.careplan.CarePlanService;
import com.example.elderlycare.careplan.CareTaskType;
import com.example.elderlycare.careplan.FrequencyType;
import com.example.elderlycare.common.NotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CareExecutionService {
  private final CareExecutionRepository repository;
  private final CarePlanService carePlanService;

  public CareExecutionService(CareExecutionRepository repository, CarePlanService carePlanService) {
    this.repository = repository;
    this.carePlanService = carePlanService;
  }

  public List<CareExecution> list() {
    return repository.findAll();
  }

  public List<CareExecution> listByResidentId(long residentId) {
    return repository.findByResidentId(residentId);
  }

  public List<CareExecution> listByResidentIdAndDate(long residentId, LocalDate date) {
    return repository.findByResidentIdAndScheduledDate(residentId, date);
  }

  public List<CareExecution> listByStaffId(long staffId) {
    return repository.findByStaffId(staffId);
  }

  public List<CareExecution> listByCarePlanId(long carePlanId) {
    return repository.findByCarePlanId(carePlanId);
  }

  public CareExecution get(long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("CareExecution not found: " + id));
  }

  public List<CareExecution> generateDailyTasksForResident(long residentId, LocalDate date) {
    List<CarePlan> activePlans = carePlanService.listActiveByResidentId(residentId);
    List<CareExecution> executions = new ArrayList<>();

    for (CarePlan plan : activePlans) {
      boolean shouldExecute = false;

      if (plan.getFrequency() == FrequencyType.DAILY) {
        shouldExecute = true;
      } else if (plan.getFrequency() == FrequencyType.WEEKLY && plan.getScheduledDays() != null) {
        shouldExecute = plan.getScheduledDays().contains(date.getDayOfWeek());
      }

      if (shouldExecute) {
        CareExecution existing = findExistingExecution(plan.getId(), date);
        if (existing == null) {
          CareExecution execution = new CareExecution();
          execution.setCarePlanId(plan.getId());
          execution.setResidentId(residentId);
          execution.setScheduledDate(date);
          execution.setStatus(ExecutionStatus.PENDING);
          executions.add(repository.insert(execution));
        } else {
          executions.add(existing);
        }
      }
    }

    return executions;
  }

  public List<CareExecution> generateDailyTasksForAllResidents(LocalDate date) {
    List<CarePlan> allActivePlans = carePlanService.list();
    allActivePlans.removeIf(p -> !p.getActive());

    List<CareExecution> executions = new ArrayList<>();
    for (CarePlan plan : allActivePlans) {
      boolean shouldExecute = false;

      if (plan.getFrequency() == FrequencyType.DAILY) {
        shouldExecute = true;
      } else if (plan.getFrequency() == FrequencyType.WEEKLY && plan.getScheduledDays() != null) {
        shouldExecute = plan.getScheduledDays().contains(date.getDayOfWeek());
      }

      if (shouldExecute) {
        CareExecution existing = findExistingExecution(plan.getId(), date);
        if (existing == null) {
          CareExecution execution = new CareExecution();
          execution.setCarePlanId(plan.getId());
          execution.setResidentId(plan.getResidentId());
          execution.setScheduledDate(date);
          execution.setStatus(ExecutionStatus.PENDING);
          executions.add(repository.insert(execution));
        } else {
          executions.add(existing);
        }
      }
    }

    return executions;
  }

  private CareExecution findExistingExecution(long carePlanId, LocalDate date) {
    List<CareExecution> existing = repository.findByCarePlanId(carePlanId);
    return existing.stream()
        .filter(e -> date.equals(e.getScheduledDate()))
        .findFirst()
        .orElse(null);
  }

  public CareExecution create(CareExecutionUpsertRequest req) {
    CareExecution e = map(req);
    if (e.getStatus() == null) {
      e.setStatus(ExecutionStatus.PENDING);
    }
    return repository.insert(e);
  }

  public CareExecution update(long id, CareExecutionUpsertRequest req) {
    if (!repository.exists(id)) {
      throw new NotFoundException("CareExecution not found: " + id);
    }
    CareExecution e = map(req);
    return repository.upsert(id, e);
  }

  public CareExecution execute(long id, long staffId, String notes, Integer systolic, Integer diastolic,
      String medicationDetails, String rehabDetails) {
    CareExecution execution = get(id);
    execution.setStaffId(staffId);
    execution.setExecutedAt(LocalDateTime.now());
    execution.setStatus(ExecutionStatus.COMPLETED);
    execution.setNotes(notes);

    CarePlan plan = carePlanService.get(execution.getCarePlanId());
    if (plan.getTaskType() == CareTaskType.BLOOD_PRESSURE) {
      execution.setSystolic(systolic);
      execution.setDiastolic(diastolic);
    } else if (plan.getTaskType() == CareTaskType.MEDICATION) {
      execution.setMedicationDetails(medicationDetails);
    } else if (plan.getTaskType() == CareTaskType.REHABILITATION) {
      execution.setRehabDetails(rehabDetails);
    }

    return repository.upsert(id, execution);
  }

  public CareExecution skip(long id, long staffId, String reason) {
    CareExecution execution = get(id);
    execution.setStaffId(staffId);
    execution.setExecutedAt(LocalDateTime.now());
    execution.setStatus(ExecutionStatus.SKIPPED);
    execution.setNotes(reason);
    return repository.upsert(id, execution);
  }

  public void delete(long id) {
    if (!repository.exists(id)) {
      throw new NotFoundException("CareExecution not found: " + id);
    }
    repository.delete(id);
  }

  private static CareExecution map(CareExecutionUpsertRequest req) {
    CareExecution e = new CareExecution();
    e.setCarePlanId(req.carePlanId());
    e.setResidentId(req.residentId());
    e.setStaffId(req.staffId());
    e.setScheduledDate(req.scheduledDate());
    e.setExecutedAt(req.executedAt());
    e.setStatus(req.status());
    e.setNotes(req.notes());
    e.setSystolic(req.systolic());
    e.setDiastolic(req.diastolic());
    e.setMedicationDetails(req.medicationDetails());
    e.setRehabDetails(req.rehabDetails());
    return e;
  }
}
