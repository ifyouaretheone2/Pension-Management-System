package com.example.elderlycare.activity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class ActivityRepository {
  private final ConcurrentHashMap<Long, Activity> data = new ConcurrentHashMap<>();
  private final AtomicLong idSeq = new AtomicLong(0);

  public List<Activity> findAll() {
    ArrayList<Activity> list = new ArrayList<>(data.values());
    list.sort(Comparator.comparing(Activity::getId));
    return list;
  }

  public Optional<Activity> findById(long id) {
    return Optional.ofNullable(data.get(id));
  }

  public Activity insert(Activity activity) {
    long id = idSeq.incrementAndGet();
    activity.setId(id);
    data.put(id, activity);
    return activity;
  }

  public Activity upsert(long id, Activity activity) {
    activity.setId(id);
    data.put(id, activity);
    idSeq.accumulateAndGet(id, Math::max);
    return activity;
  }

  public boolean exists(long id) {
    return data.containsKey(id);
  }

  public void delete(long id) {
    data.remove(id);
  }
}

