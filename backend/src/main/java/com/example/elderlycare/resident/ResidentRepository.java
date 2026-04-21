package com.example.elderlycare.resident;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class ResidentRepository {
  private final ConcurrentHashMap<Long, Resident> data = new ConcurrentHashMap<>();
  private final AtomicLong idSeq = new AtomicLong(0);

  public List<Resident> findAll() {
    ArrayList<Resident> list = new ArrayList<>(data.values());
    list.sort(Comparator.comparing(Resident::getId));
    return list;
  }

  public Optional<Resident> findById(long id) {
    return Optional.ofNullable(data.get(id));
  }

  public Resident insert(Resident resident) {
    long id = idSeq.incrementAndGet();
    resident.setId(id);
    data.put(id, resident);
    return resident;
  }

  public Resident upsert(long id, Resident resident) {
    resident.setId(id);
    data.put(id, resident);
    idSeq.accumulateAndGet(id, Math::max);
    return resident;
  }

  public boolean exists(long id) {
    return data.containsKey(id);
  }

  public void delete(long id) {
    data.remove(id);
  }
}

