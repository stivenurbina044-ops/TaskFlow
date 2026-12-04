package com.taskflow.api.service;

import java.util.List;
import java.util.Optional;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.model.Category;
import com.taskflow.api.repository.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll(Sort.by("id")).stream()
                .map(CategoryResponseDTO::from)
                .toList();
    }

    @Transactional
    public CategoryResponseDTO createCategory(CategoryRequestDTO request) {
        return CategoryResponseDTO.from(categoryRepository.save(new Category(request.name(), request.description())));
    }

    @Transactional(readOnly = true)
    public Optional<CategoryResponseDTO> getCategoryById(Long id) {
        return categoryRepository.findById(id).map(CategoryResponseDTO::from);
    }

    @Transactional
    public boolean deleteCategory(Long id) {
        return categoryRepository.deleteByCategoryId(id) > 0;
    }
}
