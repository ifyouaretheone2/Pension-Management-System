package com.example.elderlycare.activity;

import com.example.elderlycare.common.NotFoundException;
import com.example.elderlycare.resident.ResidentRepository;
import com.example.elderlycare.staff.StaffRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ActivityService {
  private final ActivityRepository repository;
  private final StaffRepository staffRepository;
  private final ResidentRepository residentRepository;

  public ActivityService(
      ActivityRepository repository,
      StaffRepository staffRepository,
      ResidentRepository residentRepository) {
    this.repository = repository;
    this.staffRepository = staffRepository;
    this.residentRepository = residentRepository;
  }

  public List<Activity> list() {
    return repository.findAll();
  }

  public Activity get(long id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new NotFoundException("Activity not found: " + id));
  }

  public Activity create(ActivityUpsertRequest req) {
    validateRefs(req);
    Activity a = map(req);
    return repository.insert(a);
  }

  public Activity update(long id, ActivityUpsertRequest req) {
    if (!repository.exists(id)) {
      throw new NotFoundException("Activity not found: " + id);
    }
    validateRefs(req);
    Activity a = map(req);
    return repository.upsert(id, a);
  }

  public void delete(long id) {
    if (!repository.exists(id)) {
      throw new NotFoundException("Activity not found: " + id);
    }
    repository.delete(id);
  }

  private void validateRefs(ActivityUpsertRequest req) {
    if (req.startTime().isAfter(req.endTime())) {
      throw new IllegalArgumentException("startTime must be <= endTime");
    }
    if (req.organizerStaffId() != null && !staffRepository.exists(req.organizerStaffId())) {
      throw new IllegalArgumentException("organizerStaffId not found: " + req.organizerStaffId());
    }
    for (Long rid : req.participantResidentIds()) {
      if (rid == null) {
        throw new IllegalArgumentException("participantResidentIds contains null");
      }
      if (!residentRepository.exists(rid)) {
        throw new IllegalArgumentException("resident not found: " + rid);
      }
    }
  }

  private static Activity map(ActivityUpsertRequest req) {
    Activity a = new Activity();
    a.setTitle(req.title());
    a.setLocation(req.location());
    a.setStartTime(req.startTime());
    a.setEndTime(req.endTime());
    a.setOrganizerStaffId(req.organizerStaffId());
    a.setParticipantResidentIds(new ArrayList<>(req.participantResidentIds()));
    return a;
  }
}

