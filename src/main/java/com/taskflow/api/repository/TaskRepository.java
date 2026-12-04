package com.taskflow.api.repository;

import java.util.List;

import com.taskflow.api.model.Task;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByCompleted(boolean completed, Sort sort);

    List<Task> findByTitleContainingIgnoreCase(String title, Sort sort);

    List<Task> findByCompletedAndTitleContainingIgnoreCase(boolean completed, String title, Sort sort);

    @Modifying
    @Query("delete from Task task where task.id = :id")
    int deleteByTaskId(@Param("id") Long id);
}
