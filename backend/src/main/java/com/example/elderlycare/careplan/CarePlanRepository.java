package com.example.elderlycare.careplan;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class CarePlanRepository {
  private final ConcurrentHashMap<Long, CarePlan> data = new ConcurrentHashMap<>();
  private final AtomicLong idSeq = new AtomicLong(0);

  public List<CarePlan> findAll() {
    ArrayList<CarePlan> list = new ArrayList<>(data.values());
    list.sort(Comparator.comparing(CarePlan::getId));
    return list;
  }

  public Optional<CarePlan> findById(long id) {
    return Optional.ofNullable(data.get(id));
  }

  public List<CarePlan> findByResidentId(long residentId) {
    return data.values().stream()
        .filter(p -> residentId == p.getResidentId())
        .sorted(Comparator.comparing(CarePlan::getId))
        .collect(Collectors.toList());
  }

  public List<CarePlan> findByResidentIdAndActive(long residentId, boolean active) {
    return data.values().stream()
        .filter(p -> residentId == p.getResidentId() && active == p.getActive())
        .sorted(Comparator.comparing(CarePlan::getId))
        .collect(Collectors.toList());
  }

  public CarePlan insert(CarePlan carePlan) {
    long id = idSeq.incrementAndGet();
    carePlan.setId(id);
    data.put(id, carePlan);
    return carePlan;
  }

  public CarePlan upsert(long id, CarePlan carePlan) {
    carePlan.setId(id);
    data.put(id, carePlan);
    idSeq.accumulateAndGet(id, Math::max);
    return carePlan;
  }

  public boolean exists(long id) {
    return data.containsKey(id);
  }

  public void delete(long id) {
    data.remove(id);
  }
}
