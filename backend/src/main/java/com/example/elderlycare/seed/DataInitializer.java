package com.example.elderlycare.seed;

import com.example.elderlycare.activity.ActivityService;
import com.example.elderlycare.activity.ActivityUpsertRequest;
import com.example.elderlycare.careplan.CarePlanService;
import com.example.elderlycare.careplan.CarePlanUpsertRequest;
import com.example.elderlycare.careplan.CareTaskType;
import com.example.elderlycare.careplan.FrequencyType;
import com.example.elderlycare.resident.ResidentService;
import com.example.elderlycare.resident.ResidentUpsertRequest;
import com.example.elderlycare.staff.StaffService;
import com.example.elderlycare.staff.StaffUpsertRequest;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
  private final ResidentService residentService;
  private final StaffService staffService;
  private final ActivityService activityService;
  private final CarePlanService carePlanService;

  public DataInitializer(
      ResidentService residentService,
      StaffService staffService,
      ActivityService activityService,
      CarePlanService carePlanService) {
    this.residentService = residentService;
    this.staffService = staffService;
    this.activityService = activityService;
    this.carePlanService = carePlanService;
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

    carePlanService.create(
        new CarePlanUpsertRequest(
            r1.getId(),
            CareTaskType.BLOOD_PRESSURE,
            "每日测血压",
            "早饭后监测血压，记录收缩压和舒张压",
            FrequencyType.DAILY,
            null,
            LocalTime.of(8, 30),
            true));

    carePlanService.create(
        new CarePlanUpsertRequest(
            r1.getId(),
            CareTaskType.MEDICATION,
            "服用降压药",
            "硝苯地平缓释片，每日一次",
            FrequencyType.DAILY,
            null,
            LocalTime.of(8, 0),
            true));

    carePlanService.create(
        new CarePlanUpsertRequest(
            r1.getId(),
            CareTaskType.REHABILITATION,
            "康复训练",
            "每周一、三、五进行肢体康复训练",
            FrequencyType.WEEKLY,
            List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
            LocalTime.of(15, 0),
            true));

    carePlanService.create(
        new CarePlanUpsertRequest(
            r2.getId(),
            CareTaskType.MEDICATION,
            "服用关节药",
            "硫酸氨基葡萄糖，每日三次",
            FrequencyType.DAILY,
            null,
            LocalTime.of(7, 30),
            true));

    carePlanService.create(
        new CarePlanUpsertRequest(
            r2.getId(),
            CareTaskType.REHABILITATION,
            "膝关节康复",
            "每周二、四、六进行膝关节康复训练",
            FrequencyType.WEEKLY,
            List.of(DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.SATURDAY),
            LocalTime.of(14, 30),
            true));
  }
}

