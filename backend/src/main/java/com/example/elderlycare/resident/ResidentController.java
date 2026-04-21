package com.example.elderlycare.resident;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/residents")
public class ResidentController {
  private final ResidentService service;

  public ResidentController(ResidentService service) {
    this.service = service;
  }

  @GetMapping
  public List<Resident> list() {
    return service.list();
  }

  @GetMapping("/{id}")
  public Resident get(@PathVariable long id) {
    return service.get(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Resident create(@Valid @RequestBody ResidentUpsertRequest req) {
    return service.create(req);
  }

  @PutMapping("/{id}")
  public Resident update(@PathVariable long id, @Valid @RequestBody ResidentUpsertRequest req) {
    return service.update(id, req);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable long id) {
    service.delete(id);
  }
}

