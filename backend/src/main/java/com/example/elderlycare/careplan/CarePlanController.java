package com.example.elderlycare.careplan;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/care-plans")
public class CarePlanController {
  private final CarePlanService service;

  public CarePlanController(CarePlanService service) {
    this.service = service;
  }

  @GetMapping
  public List<CarePlan> list(
      @RequestParam(required = false) Long residentId,
      @RequestParam(required = false) Boolean activeOnly) {
    if (residentId != null) {
      if (Boolean.TRUE.equals(activeOnly)) {
        return service.listActiveByResidentId(residentId);
      }
      return service.listByResidentId(residentId);
    }
    return service.list();
  }

  @GetMapping("/{id}")
  public CarePlan get(@PathVariable long id) {
    return service.get(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CarePlan create(@Valid @RequestBody CarePlanUpsertRequest req) {
    return service.create(req);
  }

  @PutMapping("/{id}")
  public CarePlan update(@PathVariable long id, @Valid @RequestBody CarePlanUpsertRequest req) {
    return service.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable long id) {
    service.delete(id);
  }
}
