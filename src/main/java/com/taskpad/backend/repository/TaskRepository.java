package com.taskpad.backend.repository;

import com.taskpad.backend.entity.Task;
import com.taskpad.backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findAllByUser(User user, PageRequest request);

//    Page<Task> findAll(PageRequest request);
}