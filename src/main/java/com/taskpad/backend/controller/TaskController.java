package com.taskpad.backend.controller;

import com.taskpad.backend.dto.TaskRequest;
import com.taskpad.backend.dto.TaskResponse;
import com.taskpad.backend.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/u/{userId}/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable("userId") Long userId,
            @RequestBody @Valid TaskRequest request) {
        return ResponseEntity.ok(taskService.createTask(userId,request));
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(
            @PathVariable("userId") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(defaultValue = "createdAt") String sort

    ) {
        return ResponseEntity.ok(taskService.getAllTasks(userId, page, size, dir, sort).toList());
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponse> getTaskById(
            @PathVariable("userId") Long userId,
            @PathVariable Long taskId) {
        return ResponseEntity.ok(taskService.getTaskById(userId, taskId));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable("userId") Long userId,
            @PathVariable Long taskId,
            @RequestBody TaskRequest request) {
        return ResponseEntity.ok(taskService.updateTask(userId, taskId, request));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<String> deleteTask(
            @PathVariable("userId") Long userId,
            @PathVariable Long taskId) {
        taskService.deleteTask(userId, taskId);
        return ResponseEntity.ok("Task deleted successfully");
    }
}