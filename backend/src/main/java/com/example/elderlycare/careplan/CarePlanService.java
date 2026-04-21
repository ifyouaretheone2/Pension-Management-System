package com.example.elderlycare.careplan;

import com.example.elderlycare.common.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CarePlanService {
  private final CarePlanRepository repository;

  public CarePlanService(CarePlanRepository repository) {
    this.repository = repository;
  }

  public List<CarePlan> list() {
    return repository.findAll();
  }

  public List<CarePlan> listByResidentId(long residentId) {
    return repository.findByResidentId(residentId);
  }

  public List<CarePlan> listActiveByResidentId(long residentId) {
    return repository.findByResidentIdAndActive(residentId, true);
  }

  public CarePlan get(long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("CarePlan not found: " + id));
  }

  public CarePlan create(CarePlanUpsertRequest req) {
    CarePlan p = map(req);
    return repository.insert(p);
  }

  public CarePlan update(long id, CarePlanUpsertRequest req) {
    if (!repository.exists(id)) {
      throw new NotFoundException("CarePlan not found: " + id);
    }
    CarePlan p = map(req);
    return repository.upsert(id, p);
  }

  public void delete(long id) {
    if (!repository.exists(id)) {
      throw new NotFoundException("CarePlan not found: " + id);
    }
    repository.delete(id);
  }

  private static CarePlan map(CarePlanUpsertRequest req) {
    CarePlan p = new CarePlan();
    p.setResidentId(req.residentId());
    p.setTaskType(req.taskType());
    p.setTaskName(req.taskName());
    p.setDescription(req.description());
    p.setFrequency(req.frequency());
    p.setScheduledDays(req.scheduledDays());
    p.setScheduledTime(req.scheduledTime());
    p.setActive(req.active());
    return p;
  }
}
