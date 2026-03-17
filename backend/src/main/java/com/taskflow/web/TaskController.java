package com.taskflow.web;

import com.taskflow.model.Task;
import com.taskflow.repo.InMemoryTaskRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {
  private final InMemoryTaskRepository repository;

  public TaskController(InMemoryTaskRepository repository) {
    this.repository = repository;
  }

  @GetMapping
  public List<Task> list() {
    return repository.findAll();
  }

  @PostMapping
  public ResponseEntity<Task> create(@RequestBody TaskRequest request) {
    if (request.getTitle() == null || request.getTitle().isBlank()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
    String status = request.getStatus() == null ? "To Do" : request.getStatus();
    String priority = request.getPriority() == null ? "Medium" : request.getPriority();
    Task created = repository.create(request.getTitle(), request.getDescription(), status, priority);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Task> update(@PathVariable("id") long id, @RequestBody TaskRequest request) {
    Task updated = repository.update(id, request.getTitle(), request.getDescription(), request.getStatus(), request.getPriority());
    if (updated == null) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
    return ResponseEntity.ok(updated);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable("id") long id) {
    Task removed = repository.delete(id);
    if (removed == null) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
    return ResponseEntity.noContent().build();
  }
}
