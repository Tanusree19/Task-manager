package com.example.taskmanagerbackend.task;

import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.google.cloud.firestore.Firestore;

@RestController
@RequestMapping("/api/tasks")
@ConditionalOnBean(Firestore.class)
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/subscribe")
    public SseEmitter subscribe() {
        return taskService.subscribe();
    }

    @GetMapping
    public List<TaskDto> list() {
        return taskService.listTasks();
    }

    @PostMapping
    public TaskDto create(@RequestBody CreateTaskRequest body) {
        return taskService.createTask(body);
    }

    @PatchMapping("/{id}")
    public TaskDto patch(@PathVariable String id, @RequestBody PatchTaskRequest body) {
        return taskService.patchTask(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
