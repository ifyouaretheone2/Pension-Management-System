package com.example.elderlycare.staff;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class StaffRepository {
  private final ConcurrentHashMap<Long, Staff> data = new ConcurrentHashMap<>();
  private final AtomicLong idSeq = new AtomicLong(0);

  public List<Staff> findAll() {
    ArrayList<Staff> list = new ArrayList<>(data.values());
    list.sort(Comparator.comparing(Staff::getId));
    return list;
  }

  public Optional<Staff> findById(long id) {
    return Optional.ofNullable(data.get(id));
  }

  public Staff insert(Staff staff) {
    long id = idSeq.incrementAndGet();
    staff.setId(id);
    data.put(id, staff);
    return staff;
  }

  public Staff upsert(long id, Staff staff) {
    staff.setId(id);
    data.put(id, staff);
    idSeq.accumulateAndGet(id, Math::max);
    return staff;
  }

  public boolean exists(long id) {
    return data.containsKey(id);
  }

  public void delete(long id) {
    data.remove(id);
  }
}

