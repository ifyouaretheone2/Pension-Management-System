package com.example.elderlycare.careexecution;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class CareExecutionRepository {
  private final ConcurrentHashMap<Long, CareExecution> data = new ConcurrentHashMap<>();
  private final AtomicLong idSeq = new AtomicLong(0);

  public List<CareExecution> findAll() {
    ArrayList<CareExecution> list = new ArrayList<>(data.values());
    list.sort(Comparator.comparing(CareExecution::getExecutedAt, Comparator.nullsLast(Comparator.reverseOrder()))
        .thenComparing(CareExecution::getId, Comparator.reverseOrder()));
    return list;
  }

  public Optional<CareExecution> findById(long id) {
    return Optional.ofNullable(data.get(id));
  }

  public List<CareExecution> findByResidentId(long residentId) {
    return data.values().stream()
        .filter(e -> residentId == e.getResidentId())
        .sorted(Comparator.comparing(CareExecution::getExecutedAt, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(CareExecution::getId, Comparator.reverseOrder()))
        .collect(Collectors.toList());
  }

  public List<CareExecution> findByResidentIdAndScheduledDate(long residentId, LocalDate scheduledDate) {
    return data.values().stream()
        .filter(e -> residentId == e.getResidentId() && scheduledDate.equals(e.getScheduledDate()))
        .sorted(Comparator.comparing(CareExecution::getExecutedAt, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(CareExecution::getId, Comparator.reverseOrder()))
        .collect(Collectors.toList());
  }

  public List<CareExecution> findByStaffId(long staffId) {
    return data.values().stream()
        .filter(e -> staffId == e.getStaffId())
        .sorted(Comparator.comparing(CareExecution::getExecutedAt, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(CareExecution::getId, Comparator.reverseOrder()))
        .collect(Collectors.toList());
  }

  public List<CareExecution> findByCarePlanId(long carePlanId) {
    return data.values().stream()
        .filter(e -> carePlanId == e.getCarePlanId())
        .sorted(Comparator.comparing(CareExecution::getExecutedAt, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(CareExecution::getId, Comparator.reverseOrder()))
        .collect(Collectors.toList());
  }

  public CareExecution insert(CareExecution execution) {
    long id = idSeq.incrementAndGet();
    execution.setId(id);
    data.put(id, execution);
    return execution;
  }

  public CareExecution upsert(long id, CareExecution execution) {
    execution.setId(id);
    data.put(id, execution);
    idSeq.accumulateAndGet(id, Math::max);
    return execution;
  }

  public boolean exists(long id) {
    return data.containsKey(id);
  }

  public void delete(long id) {
    data.remove(id);
  }
}
