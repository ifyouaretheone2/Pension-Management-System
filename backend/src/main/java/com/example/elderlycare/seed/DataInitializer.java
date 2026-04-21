package com.example.elderlycare.seed;

import com.example.elderlycare.activity.ActivityService;
import com.example.elderlycare.activity.ActivityUpsertRequest;
import com.example.elderlycare.resident.ResidentService;
import com.example.elderlycare.resident.ResidentUpsertRequest;
import com.example.elderlycare.staff.StaffService;
import com.example.elderlycare.staff.StaffUpsertRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
  private final ResidentService residentService;
  private final StaffService staffService;
  private final ActivityService activityService;

  public DataInitializer(
      ResidentService residentService, StaffService staffService, ActivityService activityService) {
    this.residentService = residentService;
    this.staffService = staffService;
    this.activityService = activityService;
  }

  @Override
  public void run(String... args) {
    var r1 =
        residentService.create(
            new ResidentUpsertRequest(
                "张奶奶",
                "女",
                78,
                "A-301",
                "张先生",
                "13800000001",
                "高血压，需规律测压",
                LocalDate.now().minusMonths(3)));
    var r2 =
        residentService.create(
            new ResidentUpsertRequest(
                "李爷爷",
                "男",
                82,
                "B-210",
                "李女士",
                "13800000002",
                "膝关节不适，注意防跌倒",
                LocalDate.now().minusMonths(1)));

    var s1 = staffService.create(new StaffUpsertRequest("王护工", "护工", "13900000001", true));
    var s2 = staffService.create(new StaffUpsertRequest("赵护士", "护士", "13900000002", true));

    activityService.create(
        new ActivityUpsertRequest(
            "晨间太极",
            "一楼活动室",
            LocalDateTime.now().withHour(9).withMinute(0).withSecond(0).withNano(0),
            LocalDateTime.now().withHour(10).withMinute(0).withSecond(0).withNano(0),
            s2.getId(),
            List.of(r1.getId(), r2.getId())));

    activityService.create(
        new ActivityUpsertRequest(
            "健康讲座：控糖饮食",
            "二楼多功能厅",
            LocalDateTime.now().plusDays(1).withHour(15).withMinute(0).withSecond(0).withNano(0),
            LocalDateTime.now().plusDays(1).withHour(16).withMinute(0).withSecond(0).withNano(0),
            s1.getId(),
            List.of(r1.getId())));
  }
}

