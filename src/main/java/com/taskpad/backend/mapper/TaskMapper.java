package com.taskpad.backend.mapper;

import com.taskpad.backend.dto.TaskRequest;
import com.taskpad.backend.dto.TaskResponse;
import com.taskpad.backend.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    TaskMapper INSTANCE = Mappers.getMapper(TaskMapper.class);

    Task toEntity(TaskRequest request);

    TaskResponse toResponse(Task task);
}