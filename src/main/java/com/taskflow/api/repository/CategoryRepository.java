package com.taskflow.api.repository;

import com.taskflow.api.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByNameIgnoreCase(String name);

    @Modifying
    @Query("delete from Category category where category.id = :id")
    int deleteByCategoryId(@Param("id") Long id);
}
