package com.example.elderlycare.staff;

import com.example.elderlycare.common.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StaffService {
  private final StaffRepository repository;

  public StaffService(StaffRepository repository) {
    this.repository = repository;
  }

  public List<Staff> list() {
    return repository.findAll();
  }

  public Staff get(long id) {
    return repository.findById(id).orElseThrow(() -> new NotFoundException("Staff not found: " + id));
  }

  public Staff create(StaffUpsertRequest req) {
    Staff s = map(req);
    return repository.insert(s);
  }

  public Staff update(long id, StaffUpsertRequest req) {
    if (!repository.exists(id)) {
      throw new NotFoundException("Staff not found: " + id);
    }
    Staff s = map(req);
    return repository.upsert(id, s);
  }

  public void delete(long id) {
    if (!repository.exists(id)) {
      throw new NotFoundException("Staff not found: " + id);
    }
    repository.delete(id);
  }

  private static Staff map(StaffUpsertRequest req) {
    Staff s = new Staff();
    s.setName(req.name());
    s.setRole(req.role());
    s.setPhone(req.phone());
    s.setOnDuty(req.onDuty());
    return s;
  }
}

