package com.taskflow.api.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.model.Category;
import com.taskflow.api.repository.CategoryRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {
    private static final String DUPLICATE_NAME = "Ya existe una categoría con ese nombre.";
    private static final int MYSQL_DUPLICATE_ENTRY = 1062;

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
        String name = request.name().strip();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException(DUPLICATE_NAME);
        }

        try {
            return CategoryResponseDTO.from(categoryRepository.saveAndFlush(new Category(name, request.description())));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getMostSpecificCause() instanceof SQLException sqlException
                    && sqlException.getErrorCode() == MYSQL_DUPLICATE_ENTRY) {
                throw new DuplicateResourceException(DUPLICATE_NAME, exception);
            }
            throw exception;
        }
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
