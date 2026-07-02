package com.taskpad.backend.service.impl;

import com.taskpad.backend.dto.TaskRequest;
import com.taskpad.backend.dto.TaskResponse;
import com.taskpad.backend.entity.Task;
import com.taskpad.backend.entity.User;
import com.taskpad.backend.exception.TaskNotFoundException;
import com.taskpad.backend.exception.UserNotFoundException;
import com.taskpad.backend.mapper.TaskMapper;
import com.taskpad.backend.repository.TaskRepository;
import com.taskpad.backend.repository.UserRepository;
import com.taskpad.backend.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class TaskServiceImpl implements TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskServiceImpl.class);
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final UserRepository userRepository;

    public TaskServiceImpl(TaskRepository taskRepository, TaskMapper taskMapper,
                           UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
        this.userRepository = userRepository;
    }

    @Override
    public TaskResponse createTask(Long userId, TaskRequest request) {
        Task task = taskMapper.toEntity(request);
        task.setUser(fetchUser(userId));
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Override
    public Page<TaskResponse> getAllTasks(Long userId, int page, int size, String dir, String sort) {
        Sort.Direction direction = dir.equalsIgnoreCase("ASC") ?
                Sort.Direction.ASC : Sort.Direction.DESC;

        User user = fetchUser(userId);

        return toResponsePage(taskRepository.findAllByUser(user,
                PageRequest.of(page, size, direction, sort)));
    }

    private Page<TaskResponse> toResponsePage(Page<Task> page) {
        return page.map(taskMapper::toResponse);
    }

    @Override
    public TaskResponse getTaskById(Long userId, Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        return taskMapper.toResponse(task);
    }

    @Override
    public TaskResponse updateTask(Long userId, Long id, TaskRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status());

        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Override
    public void deleteTask(Long userId, Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        taskRepository.delete(task);
    }

    private User fetchUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with userId - {}", userId);
                    return new UserNotFoundException("User not found");
                });
    }
}