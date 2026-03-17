package com.taskflow.repo;

import com.taskflow.model.Task;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryTaskRepository {
  private final Map<Long, Task> tasks = new ConcurrentHashMap<>();
  private final AtomicLong idSeq = new AtomicLong(1000);

  public List<Task> findAll() {
    List<Task> results = new ArrayList<>(tasks.values());
    results.sort(Comparator.comparing(Task::getCreatedAt));
    return results;
  }

  public Task create(String title, String description, String status, String priority) {
    long id = idSeq.incrementAndGet();
    Task task = new Task(id, title, description, status, priority, Instant.now());
    tasks.put(id, task);
    return task;
  }

  public Task update(long id, String title, String description, String status, String priority) {
    Task existing = tasks.get(id);
    if (existing == null) {
      return null;
    }
    existing.setTitle(title != null ? title : existing.getTitle());
    existing.setDescription(description != null ? description : existing.getDescription());
    existing.setStatus(status != null ? status : existing.getStatus());
    existing.setPriority(priority != null ? priority : existing.getPriority());
    return existing;
  }

  public Task delete(long id) {
    return tasks.remove(id);
  }
}
