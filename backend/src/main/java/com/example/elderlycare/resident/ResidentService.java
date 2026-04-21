package com.example.elderlycare.resident;

import com.example.elderlycare.common.NotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ResidentService {
  private final ResidentRepository repository;

  public ResidentService(ResidentRepository repository) {
    this.repository = repository;
  }

  public List<Resident> list() {
    return repository.findAll();
  }

  public Resident get(long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Resident not found: " + id));
  }

  public Resident create(ResidentUpsertRequest req) {
    Resident r = map(req);
    return repository.insert(r);
  }

  public Resident update(long id, ResidentUpsertRequest req) {
    if (!repository.exists(id)) {
      throw new NotFoundException("Resident not found: " + id);
    }
    Resident r = map(req);
    return repository.upsert(id, r);
  }

  public void delete(long id) {
    if (!repository.exists(id)) {
      throw new NotFoundException("Resident not found: " + id);
    }
    repository.delete(id);
  }

  private static Resident map(ResidentUpsertRequest req) {
    Resident r = new Resident();
    r.setName(req.name());
    r.setGender(req.gender());
    r.setAge(req.age());
    r.setRoomNo(req.roomNo());
    r.setContactName(req.contactName());
    r.setContactPhone(req.contactPhone());
    r.setHealthNotes(req.healthNotes());
    r.setCheckInDate(req.checkInDate());
    return r;
  }
}

