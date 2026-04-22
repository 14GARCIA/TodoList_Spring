package com.example.todoList.Task;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ITaskRepository extends JpaRepository<taskModel, UUID> {
  List<taskModel> findByUserId(UUID userId);
  
}
